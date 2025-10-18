package dev.boredhuman.renderer;

import dev.boredhuman.ICommandHandler;
import dev.boredhuman.CommandHandlerReference;
import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.commands.DrawCommand;
import dev.boredhuman.commands.GetTextureCommand;
import dev.boredhuman.commands.ICommand;
import dev.boredhuman.commands.UpdateClientCommand;
import dev.boredhuman.commands.UpdateServerCommand;
import dev.boredhuman.renderer.objects.FrameBufferObject;
import dev.boredhuman.renderer.state.DataManager;
import dev.boredhuman.renderer.state.FrameBufferState;
import dev.boredhuman.renderer.state.ProgramState;
import dev.boredhuman.renderer.state.RasterizerState;
import dev.boredhuman.renderer.state.SamplerState;
import dev.boredhuman.renderer.state.TextureState;
import dev.boredhuman.renderer.state.VertexArrayState;
import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.PrimitiveTypes;
import dev.boredhuman.types.ResourceTypes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Renderer {
	public static long FRAME_COMPLETE_TIME = System.currentTimeMillis();
	public static final long CACHE_LIFETIME = 5000;
	private static final List<ICommand> COMMANDS = new ArrayList<>();
	public static final List<UpdateClientCommand> EVENTS = new ArrayList<>();

	public static void addCommand(ICommand command) {
		Renderer.COMMANDS.add(command);
	}

	public static void addServerCommand(int serverDataType, Object serverData) {
		UpdateServerCommand updateServerCommand = new UpdateServerCommand();
		updateServerCommand.serverDataType = serverDataType;
		updateServerCommand.serverData = serverData;
		Renderer.addCommand(updateServerCommand);
	}

	public static void drawElement(int topology, int count, int type, long eboOffset) {
		// this creates the program if it's not made
		// and flushes any uniform updates
		int program = ProgramState.prepare();
		int[] buffers = VertexArrayState.getBuffers();

		int boundFrameBuffer = FrameBufferState.DRAW_FRAMEBUFFER_BINDING;
		int colorTexture = 0;
		int depthTexture = 0;

		if (boundFrameBuffer != 0) {
			FrameBufferObject frameBufferObject = FrameBufferState.getFrameBufferObject(GLConstants.GL_DRAW_FRAMEBUFFER);
			colorTexture = frameBufferObject.colorAttachment0;
			depthTexture = frameBufferObject.depthAttachment;
		}

		DrawCommand drawCommand = new DrawCommand();
		drawCommand.renderPipeline = RasterizerState.prepare();
		drawCommand.topology = Converter.topology(topology);
		drawCommand.count = count;
		drawCommand.elementType = Converter.convertPrimitiveType(type);
		drawCommand.first = (int) (eboOffset / Renderer.elementSize(drawCommand.elementType));
		drawCommand.colorTexture = colorTexture;
		drawCommand.depthTexture = depthTexture;
		drawCommand.program = program;
		drawCommand.attributesDefinition = VertexArrayState.prepare();
		drawCommand.elementBufferIdentifier = VertexArrayState.getElementBuffer();
		drawCommand.buffers = Arrays.copyOf(buffers, buffers.length);
		drawCommand.textures = TextureState.getTextures();
		drawCommand.samplers = TextureState.getSamplers();

		Renderer.addCommand(drawCommand);
	}

	public static void endFrame() {
		Renderer.swapCommands();
		Renderer.FRAME_COMPLETE_TIME = System.currentTimeMillis();

		RasterizerState.cleanup();
		SamplerState.cleanup();
	}

	public static void swapCommands() {
		Renderer.processCommands(Renderer.sendCommands());
	}

	public static List<ICommand> sendCommands() {
		CommandHandlerReference rendererReference = ICommandHandler.COMMAND_HANDLER_REFERENCE;
		List<ICommand> commands = rendererReference.commandHandler.exchange(Renderer.COMMANDS);

		Renderer.COMMANDS.clear();

		return commands;
	}

	private static void processCommands(List<ICommand> commands) {
		for (ICommand command : commands) {
			List<UpdateClientCommand> updateClientCommands = new ArrayList<>();

			switch (command.type()) {
				case CommandTypes.DELETE_RESOURCE: {
					DeleteCommand deleteCommand = (DeleteCommand) command;

					if (deleteCommand.resourceType == ResourceTypes.DATA) {
						DataManager.free(deleteCommand.resourceIdentifier);
					}
				}
				break;
				case CommandTypes.UPDATE_CLIENT: {
					updateClientCommands.add((UpdateClientCommand) command);
				}
				break;
				default: {
					throw new RuntimeException(String.format("Unsupported command type %d\n", command.type()));
				}
			}

			synchronized (Renderer.EVENTS) {
				Renderer.EVENTS.addAll(updateClientCommands);
			}
		}
	}

	public static void getTexture(int texIdentifier, int x, int y, int width, int height, long dst) {
		GetTextureCommand getTextureCommand = new GetTextureCommand();
		getTextureCommand.textureIdentifier = texIdentifier;
		getTextureCommand.x = x;
		getTextureCommand.y = y;
		getTextureCommand.width = width;
		getTextureCommand.height = height;

		long sizeCompact = width * height * 4L;
		long serverDstAddress = UnsafeProvider.allocateMemory(sizeCompact);

		DataCommand dataCommand = DataManager.createDataCommand(serverDstAddress, sizeCompact);

		getTextureCommand.imageDstDataIdentifier = dataCommand.identifier;
		Renderer.addCommand(dataCommand);
		Renderer.addCommand(getTextureCommand);

		List<ICommand> response = Renderer.sendCommands();

		// copy from the server data to our data
		UnsafeProvider.UNSAFE.copyMemory(serverDstAddress, dst, sizeCompact);

		// process the remaining commands normally
		Renderer.processCommands(response);
	}

	public static void printStatus() {
		try {
			Class<?> minecrafClass = Class.forName("net.minecraft.client.Minecraft");
			Method getInstanceMethod = minecrafClass.getDeclaredMethod("getInstance");
			Class<?> loadingOverlayClass = Class.forName("net.minecraft.client.gui.screens.LoadingOverlay");
			Class<?> simpleReloadClass = Class.forName("net.minecraft.server.packs.resources.SimpleReloadInstance");

			Field overlayField = minecrafClass.getDeclaredField("overlay");
			overlayField.setAccessible(true);

			Object mc = getInstanceMethod.invoke(null);
			Object overlay = overlayField.get(mc);

			if (overlay == null) {
				return;
			}

			Field reloadField = loadingOverlayClass.getDeclaredField("reload");
			reloadField.setAccessible(true);

			Object reload = reloadField.get(overlay);

			if (reload == null) {
				return;
			}

			Field allDoneField = simpleReloadClass.getDeclaredField("allDone");
			allDoneField.setAccessible(true);

			Object allDone = allDoneField.get(reload);

			CompletableFuture<?> completableFuture = (CompletableFuture<?>) allDone;
			if (!completableFuture.isDone()) {
				System.out.println("sleeping 60 second");
				Thread.sleep(60_000);
				Profiler.log();
			}

			System.out.println(allDone);
		} catch (Throwable err) {
			throw new RuntimeException(err);
		}
	}

	public static int elementSize(int primitiveType) {
		switch (primitiveType) {
			case PrimitiveTypes.UNSIGNED_BYTE:
				return 1;
			case PrimitiveTypes.UNSIGNED_SHORT:
				return 2;
			case PrimitiveTypes.UNSIGNED_INT:
				return 4;
			default:
				throw new RuntimeException(String.format("Unsupported element type %d\n", primitiveType));
		}
	}
}
