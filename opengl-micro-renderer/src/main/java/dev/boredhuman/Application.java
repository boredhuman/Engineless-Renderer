package dev.boredhuman;

import dev.boredhuman.commands.UpdateClientCommand;
import dev.boredhuman.external.NativeRenderer;
import dev.boredhuman.gl.GLRenderer;
import dev.boredhuman.launcher.SimpleLauncher;
import dev.boredhuman.types.client.CharacterTyped;
import dev.boredhuman.types.client.ClientDataTypes;
import dev.boredhuman.types.client.FramebufferResize;
import dev.boredhuman.types.client.KeyUpdate;
import dev.boredhuman.types.client.MouseButton;
import dev.boredhuman.types.client.MouseEnter;
import dev.boredhuman.types.client.MousePosition;
import dev.boredhuman.types.client.MouseScroll;
import dev.boredhuman.types.client.WindowFocused;
import dev.boredhuman.types.client.WindowResize;
import dev.boredhuman.types.server.CreateWindow;
import dev.boredhuman.types.server.CursorModes;
import dev.boredhuman.types.server.UpdateCursorMode;
import org.lwjgl.glfw.GLFW;

public class Application {
	private long window = -1L;
	public CommandHandler commandHandler;
	public CommandProcessor commandProcessor;
	public Renderer renderer;
	private Thread mcThread;
	private boolean glRenderer = true;

	public Application(String libName) {
		if (!GLFW.glfwInit()) {
			throw new RuntimeException("GLFW failed to initialized");
		}

		if (libName != null) {
			this.glRenderer = false;
		}

		this.commandHandler = new CommandHandler();
		if (this.glRenderer) {
			System.out.println("Using builtin gl renderer");
			this.renderer = new GLRenderer(true);
		} else {
			System.out.printf("Using native renderer with lib %s\n", libName);
			this.renderer = new NativeRenderer(libName);
		}
		this.commandProcessor = new CommandProcessor(this);
		ICommandHandler.COMMAND_HANDLER_REFERENCE.commandHandler = this.commandHandler;
	}

	public void createWindow(CreateWindow createWindow) {
		int width = createWindow.width;
		int height = createWindow.height;

		GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_DEBUG, GLFW.GLFW_TRUE);
		if (this.glRenderer) {
			GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_OPENGL_API);
		} else {
			GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_NO_API);
		}

		this.window = GLFW.glfwCreateWindow(width, height, "Window", 0L, 0L);

		if (this.window == 0L) {
			throw new RuntimeException("Failed to create window");
		}

		WindowResize windowResize = new WindowResize();
		windowResize.width = width;
		windowResize.height = height;
		this.sendClientState(ClientDataTypes.WINDOW_RESIZE, windowResize);

		this.setupCallbacks();

		if (!this.renderer.init(this.window, width, height)) {
			throw new RuntimeException("Failed to initialize renderer");
		} else {
			System.out.println("Initialized renderer");
		}
 	}

	public void updateCursor(UpdateCursorMode updateCursorMode) {
		int mode;

		switch (updateCursorMode.cursorMode) {
			case CursorModes.MOUSE_VISIBLE_UNBOUNDED:
				mode = GLFW.GLFW_CURSOR_NORMAL;
				break;
			case CursorModes.MOUSE_INVISIBLE:
				mode = GLFW.GLFW_CURSOR_HIDDEN;
				break;
			case CursorModes.MOUSE_DISABLED:
				mode = GLFW.GLFW_CURSOR_DISABLED;
				break;
			case CursorModes.MOUSE_VISIBLE_BOUNDED:
				mode = GLFW.GLFW_CURSOR_CAPTURED;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported cursore mode %d\n", updateCursorMode.cursorMode));
		}

		GLFW.glfwSetInputMode(this.window, GLFW.GLFW_CURSOR, mode);
	}

	public void run() {
		try {
			this.bootMinecraft();

			while (this.window == -1L) {
				this.commandProcessor.process();
			}

			while (!GLFW.glfwWindowShouldClose(this.window)) {
				GLFW.glfwPollEvents();

				if (this.glRenderer) {
					if (this.commandProcessor.process()) {
						this.renderer.present(this.window);
					}
				} else {
					this.commandProcessor.process();
				}
			}

			this.sendClientState(ClientDataTypes.WINDOW_CLOSE, null);

			System.out.println("Process exiting");

			// keep processing until game dies
			while (this.mcThread.isAlive()) {
				if (this.commandProcessor.process()) {
					this.renderer.present(this.window);
				}
			}
		} catch (Throwable err) {
			throw new RuntimeException(err);
		}
	}

	public void bootMinecraft() {
		this.mcThread = new Thread(() -> {
			try {
				SimpleLauncher.boot();
			} catch (Throwable err) {
				throw new RuntimeException("Minecraft crashed", err);
			}
		});

		this.mcThread.start();
	}

	private void setupCallbacks() {
		Application.closeIfPresent(GLFW.glfwSetMouseButtonCallback(this.window, (window, button, action, mods) ->  {
			MouseButton mouseUpdate = new MouseButton();
			mouseUpdate.button = button;
			mouseUpdate.action = action;
			mouseUpdate.mods = mods;
			this.sendClientState(ClientDataTypes.MOUSE_BUTTON, mouseUpdate);
		}));

		Application.closeIfPresent(GLFW.glfwSetCursorPosCallback(this.window, (window, x, y) -> {
			MousePosition mousePosition = new MousePosition();
			mousePosition.x = x;
			mousePosition.y = y;
			this.sendClientState(ClientDataTypes.MOUSE_POSITION, mousePosition);
		}));

		Application.closeIfPresent(GLFW.glfwSetCursorEnterCallback(this.window, (window, entered) -> {
			MouseEnter mouseEnter = new MouseEnter();
			mouseEnter.entered = entered;
			this.sendClientState(ClientDataTypes.MOUSE_ENTER, mouseEnter);
		}));

		Application.closeIfPresent(GLFW.glfwSetScrollCallback(this.window, (window, x, y) -> {
			MouseScroll mouseScroll = new MouseScroll();
			mouseScroll.x = x;
			mouseScroll.y = y;
			this.sendClientState(ClientDataTypes.MOUSE_SCROLL, mouseScroll);
		}));

		Application.closeIfPresent(GLFW.glfwSetKeyCallback(this.window, (window, key, scancode, action, mods) -> {
			KeyUpdate keyUpdate = new KeyUpdate();
			keyUpdate.key = key;
			keyUpdate.scancode = scancode;
			keyUpdate.action = action;
			keyUpdate.mods = mods;
			this.sendClientState(ClientDataTypes.KEY_UPDATE, keyUpdate);
		}));

		Application.closeIfPresent(GLFW.glfwSetCharModsCallback(this.window, (window, codepoint, mods) -> {
			CharacterTyped characterTyped = new CharacterTyped();
			characterTyped.codepoint = codepoint;
			characterTyped.mods = mods;
			this.sendClientState(ClientDataTypes.CHARACTER_TYPED, characterTyped);
		}));

		Application.closeIfPresent(GLFW.glfwSetWindowSizeCallback(this.window, (window, width, height) -> {
			this.renderer.resize(width, height);
			WindowResize windowResize = new WindowResize();
			windowResize.width = width;
			windowResize.height = height;
			this.sendClientState(ClientDataTypes.WINDOW_RESIZE, windowResize);
		}));

		Application.closeIfPresent(GLFW.glfwSetWindowFocusCallback(this.window, (window1, focused) -> {
			WindowFocused windowFocused = new WindowFocused();
			windowFocused.focused = focused;
			this.sendClientState(ClientDataTypes.WINDOW_FOCUS, windowFocused);
		}));

		Application.closeIfPresent(GLFW.glfwSetFramebufferSizeCallback(this.window, (window, width, height) -> {
			FramebufferResize framebufferResize = new FramebufferResize();
			framebufferResize.width = width;
			framebufferResize.height = height;
			this.sendClientState(ClientDataTypes.FRAMEBUFFER_RESIZE, framebufferResize);
		}));
	}

	private static void closeIfPresent(AutoCloseable closeable) {
		if (closeable != null) {
			try {
				closeable.close();
			} catch (Exception ex) {
				throw new RuntimeException(ex);
			}
		}
	}

	private void sendClientState(int clientStateType, Object clientStateData) {
		UpdateClientCommand updateClientCommand = new UpdateClientCommand();
		updateClientCommand.clientDataType = clientStateType;
		updateClientCommand.clientData = clientStateData;
		this.commandHandler.addCommand(updateClientCommand);
	}
}
