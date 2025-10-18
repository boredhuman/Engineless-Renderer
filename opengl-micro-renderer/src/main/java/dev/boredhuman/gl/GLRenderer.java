package dev.boredhuman.gl;

import dev.boredhuman.Renderer;
import dev.boredhuman.commands.ICommand;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.KHRDebug;
import org.lwjgl.system.MemoryUtil;

import java.util.ArrayList;
import java.util.List;

public class GLRenderer implements Renderer {
	private final boolean debug;
	public final TextureManager textureManager;
	public final DataManager dataManager;
	public final BufferManager bufferManager;
	public final ProgramManager programManager;
	public final AttributeDefinitionManager attributeDefinitionManager;
	public final SamplerManager samplerManager;
	public final FramebufferManager framebufferManager;
	public final DrawHandler drawHandler;
	public final PipelineManager pipelineManager;
	public StateManager stateManager;
	public final GLCommandDispatcher commandDispatcher;
	private final List<ICommand> outboundCommands = new ArrayList<>(512);

	public GLRenderer(boolean debug) {
		this.debug = debug;

		this.textureManager = new TextureManager(this);
		this.dataManager = new DataManager(this);
		this.bufferManager = new BufferManager(this);
		this.programManager = new ProgramManager();
		this.attributeDefinitionManager = new AttributeDefinitionManager(this);
		this.samplerManager = new SamplerManager(this);
		this.framebufferManager = new FramebufferManager(this);
		this.drawHandler = new DrawHandler(this);
		this.pipelineManager = new PipelineManager();
		this.commandDispatcher = new GLCommandDispatcher(this);
	}

	public void setupDebug() {
		int flags = GL11.glGetInteger(GL30.GL_CONTEXT_FLAGS);

		if ((flags & KHRDebug.GL_CONTEXT_FLAG_DEBUG_BIT) == 0) {
			return;
		}

		GL11.glEnable(KHRDebug.GL_DEBUG_OUTPUT);
		GL11.glEnable(KHRDebug.GL_DEBUG_OUTPUT_SYNCHRONOUS);

		KHRDebug.glDebugMessageCallback((source, type, id, severity, length, message, userParam) -> {
			System.out.printf("GLDebug: source %d type %d id %d severity %d\n", source, type, id, severity);
			System.out.printf("GLDebug: message %s\n", MemoryUtil.memUTF8(message, length));
		}, 0L);
	}

	public void addCommand(ICommand command) {
		this.outboundCommands.add(command);
	}

	@Override
	public boolean init(long glfwWindow, int width, int height) {
		GLFW.glfwMakeContextCurrent(glfwWindow);
		GL.createCapabilities();

		if (GL.getCapabilities().OpenGL45) {
			this.stateManager = new DirectStateAccessStateManager();
		} else {
			this.stateManager = new BasicStateManager();
		}

		String renderer = GL11.glGetString(GL11.GL_VERSION);

		System.out.printf("renderer %s\n", renderer);

		if (this.debug) {
			this.setupDebug();
		}
		return true;
	}

	@Override
	public void resize(int width, int height) {

	}

	@Override
	public List<ICommand> exchange(List<ICommand> commands) {
		this.commandDispatcher.processCommands(commands);
		return this.outboundCommands;
	}

	@Override
	public void present(long window) {
		GLFW.glfwSwapBuffers(window);
	}
}
