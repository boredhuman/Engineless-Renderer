package org.lwjgl.glfw;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import dev.boredhuman.GLFWConstants;
import dev.boredhuman.MemoryObjectManager;
import dev.boredhuman.PrimaryMonitor;
import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.Window;
import dev.boredhuman.commands.UpdateClientCommand;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.state.RasterizerState;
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
import dev.boredhuman.types.server.ServerDataTypes;
import dev.boredhuman.types.server.UpdateCursorMode;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.Pointer;

public class GLFW {
	public static long WINDOW;
	public static GLFWErrorCallback GLFW_ERROR_CALLBACK = null;
	public static GLFWMonitorCallback GLFW_MONITOR_CALLBACK = null;
	public static long GLFW_INIT;
	private static boolean CLOSED = false;

	public static double glfwGetTime() {
		long now = System.nanoTime();

		return (now - GLFW.GLFW_INIT) / 1_000_000_000D;
	}

	public static GLFWErrorCallback glfwSetErrorCallback(GLFWErrorCallbackI callback) {
		GLFWErrorCallback lastCallBack = GLFW.GLFW_ERROR_CALLBACK;

		if (callback == null) {
			GLFW.GLFW_ERROR_CALLBACK = null;
		} else {
			GLFW.GLFW_ERROR_CALLBACK = GLFWErrorCallback.create(callback);
		}

		return lastCallBack;
	}

	public static void glfwSetInputMode(long window, int mode, int value) {
		if (mode != GLFWConstants.GLFW_CURSOR) {
			throw new RuntimeException("Unsupported input mode");
		}

		UpdateCursorMode updateCursorMode = new UpdateCursorMode();
		switch (value) {
			case GLFWConstants.GLFW_CURSOR_NORMAL:
				updateCursorMode.cursorMode = CursorModes.MOUSE_VISIBLE_UNBOUNDED;
				break;
			case GLFWConstants.GLFW_CURSOR_HIDDEN:
				updateCursorMode.cursorMode = CursorModes.MOUSE_INVISIBLE;
				break;
			case GLFWConstants.GLFW_CURSOR_DISABLED:
				updateCursorMode.cursorMode = CursorModes.MOUSE_DISABLED;
				break;
			case GLFWConstants.GLFW_CURSOR_CAPTURED:
				updateCursorMode.cursorMode = CursorModes.MOUSE_VISIBLE_BOUNDED;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported cursor mode %d\n", value));
		}

		Renderer.addServerCommand(ServerDataTypes.UPDATE_CURSOR_MODE, updateCursorMode);
	}

	public static String glfwGetClipboardString(long arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static GLFWVidMode.Buffer glfwGetVideoModes(long monitorHandle) {
		return MemoryObjectManager.<PrimaryMonitor>retrieve(monitorHandle).modes;
	}

	public static String glfwGetKeyName(int key, int scancode) {
		return null;
	}

	public static boolean glfwInit() {
		GLFW.GLFW_INIT = System.nanoTime();
		return true;
	}

	public static void glfwDefaultWindowHints() {
		// NO-OP
	}

	public static GLFWScrollCallback glfwSetScrollCallback(long window, GLFWScrollCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWScrollCallback lastCallback = windowObj.scrollCallback;

		if (callback == null) {
			windowObj.scrollCallback = null;
		} else {
			windowObj.scrollCallback = new GLFWScrollCallback.Container(callback);
		}

		return lastCallback;
	}

	public static void glfwPollEvents() {
		List<UpdateClientCommand> clientStateCommands;
		synchronized (Renderer.EVENTS) {
			clientStateCommands = new ArrayList<>(Renderer.EVENTS);
			Renderer.EVENTS.clear();
		}

		Window windowObj = MemoryObjectManager.retrieve(GLFW.WINDOW);

		for (int i = 0, len = clientStateCommands.size(); i < len; i++) {
			UpdateClientCommand updateClientCommand = clientStateCommands.get(i);

			switch (updateClientCommand.clientDataType) {
				case ClientDataTypes.MOUSE_BUTTON:
					MouseButton mouseUpdate = (MouseButton) updateClientCommand.clientData;
					windowObj.mouseButtonCallback.invoke(GLFW.WINDOW, mouseUpdate.button, mouseUpdate.action, mouseUpdate.mods);
					break;
				case ClientDataTypes.MOUSE_POSITION:
					MousePosition mousePosition = (MousePosition) updateClientCommand.clientData;
					windowObj.cursorPosCallback.invoke(GLFW.WINDOW, mousePosition.x, mousePosition.y);
					break;
				case ClientDataTypes.MOUSE_ENTER:
					MouseEnter mouseEnter = (MouseEnter) updateClientCommand.clientData;
					windowObj.cursorEnterCallback.invoke(GLFW.WINDOW, mouseEnter.entered);
					break;
				case ClientDataTypes.MOUSE_SCROLL:
					MouseScroll mouseScroll = (MouseScroll) updateClientCommand.clientData;
					windowObj.scrollCallback.invoke(GLFW.WINDOW, mouseScroll.x, mouseScroll.y);
					break;
				case ClientDataTypes.KEY_UPDATE:
					KeyUpdate keyUpdate = (KeyUpdate) updateClientCommand.clientData;
					windowObj.handleKeyUpdate(keyUpdate);
					windowObj.keyCallback.invoke(GLFW.WINDOW, keyUpdate.key, keyUpdate.scancode, keyUpdate.action, keyUpdate.mods);
					break;
				case ClientDataTypes.CHARACTER_TYPED:
					CharacterTyped characterTyped = (CharacterTyped) updateClientCommand.clientData;
					windowObj.charModsCallback.invoke(GLFW.WINDOW, characterTyped.codepoint, characterTyped.mods);
					break;
				case ClientDataTypes.FRAMEBUFFER_RESIZE:
					FramebufferResize framebufferResize = (FramebufferResize) updateClientCommand.clientData;
					windowObj.framebufferSizeCallback.invoke(GLFW.WINDOW, framebufferResize.width, framebufferResize.height);
					break;
				case ClientDataTypes.WINDOW_RESIZE:
					WindowResize windowResize = (WindowResize) updateClientCommand.clientData;
					windowObj.windowSizeCallback.invoke(GLFW.WINDOW, windowResize.width, windowResize.height);
					break;
				case ClientDataTypes.WINDOW_FOCUS:
					WindowFocused windowFocused = (WindowFocused) updateClientCommand.clientData;
					windowObj.windowFocusCallback.invoke(GLFW.WINDOW, windowFocused.focused);
					break;
				case ClientDataTypes.WINDOW_CLOSE:
					GLFW.CLOSED = true;
					break;
				default:
					throw new RuntimeException(String.format("Unsupported client command %d\n", updateClientCommand.clientDataType));
			}
		}
	}

	public static void glfwGetWindowPos(long window, int[] xPos, int[] yPos) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		xPos[0] = windowObj.xPos;
		yPos[0] = windowObj.yPos;
	}

	public static GLFWCursorPosCallback glfwSetCursorPosCallback(long window, GLFWCursorPosCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWCursorPosCallback lastCallback = windowObj.cursorPosCallback;

		if (callback == null) {
			windowObj.cursorPosCallback = null;
		} else {
			windowObj.cursorPosCallback = new GLFWCursorPosCallback.Container(callback);
		}

		return lastCallback;
	}

	public static GLFWFramebufferSizeCallback glfwSetFramebufferSizeCallback(long window, GLFWFramebufferSizeCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWFramebufferSizeCallback lastCallback = windowObj.framebufferSizeCallback;

		if (callback == null) {
			windowObj.framebufferSizeCallback = null;
		} else {
			windowObj.framebufferSizeCallback = new GLFWFramebufferSizeCallback.Container(callback);
		}

		return lastCallback;
	}

	public static GLFWWindowFocusCallback glfwSetWindowFocusCallback(long window, GLFWWindowFocusCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWWindowFocusCallback lastCallback = windowObj.windowFocusCallback;

		if (callback == null) {
			windowObj.windowFocusCallback = null;
		} else {
			windowObj.windowFocusCallback = new GLFWWindowFocusCallback.Container(callback);
		}

		return lastCallback;
	}

	public static long glfwCreateWindow(int width, int height, CharSequence title, long monitor, long share) {
		RasterizerState.viewport(0, 0, width, height);

		CreateWindow createWindow = new CreateWindow();
		createWindow.width = width;
		createWindow.height = height;
		Renderer.addServerCommand(ServerDataTypes.CREATE_WINDOW, createWindow);

		return GLFW.WINDOW = MemoryObjectManager.store(new Window(width, height, title, monitor, share));
	}

	public static void glfwSetWindowTitle(long window, CharSequence title) {
		Window windowObj = MemoryObjectManager.retrieve(window);
		windowObj.title = title;
	}

	public static GLFWVidMode glfwGetVideoMode(long monitor) {
		return MemoryObjectManager.<PrimaryMonitor>retrieve(monitor).currentMode;
	}

	public static GLFWWindowPosCallback glfwSetWindowPosCallback(long window, GLFWWindowPosCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWWindowPosCallback lastCallback = windowObj.windowPosCallback;

		if (callback == null) {
			windowObj.windowPosCallback = null;
		} else {
			windowObj.windowPosCallback = new GLFWWindowPosCallback.Container(callback);
		}

		return lastCallback;
	}

	public static void glfwSwapInterval(int arg0) {
		// TODO: Vsync support?
	}

	public static GLFWDropCallback glfwSetDropCallback(long window, GLFWDropCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWDropCallback lastCallback = windowObj.dropCallback;

		if (callback == null) {
			windowObj.dropCallback = null;
		} else {
			windowObj.dropCallback = new GLFWDropCallback.Container(callback);
		}

		return lastCallback;
	}

	public static void glfwTerminate() {
		// NO-OP
	}

	public static boolean glfwWindowShouldClose(long window) {
		return GLFW.CLOSED;
	}

	public static long glfwGetWindowMonitor(long window) {
		return MemoryObjectManager.<Window>retrieve(window).monitor;
	}

	public static int glfwGetError(PointerBuffer errors) {
		return 0;
	}

	public static void glfwWaitEventsTimeout(double waitEvents) {
		// NO-OP
	}

	public static void glfwMakeContextCurrent(long makeContextCurrent) {
		// NO-OP
	}

	public static GLFWCharModsCallback glfwSetCharModsCallback(long window, GLFWCharModsCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWCharModsCallback lastCallback = windowObj.charModsCallback;

		if (callback == null) {
			windowObj.charModsCallback = null;
		} else {
			windowObj.charModsCallback = new GLFWCharModsCallback.Container(callback);
		}

		return lastCallback;
	}

	public static long glfwGetCurrentContext() {
		return 0x4321L;
	}

	public static void glfwGetFramebufferSize(long window, int[] width, int[] height) {
		Window windowObj = MemoryObjectManager.retrieve(window);
		width[0] = windowObj.framebufferWidth;
		height[0] = windowObj.framebufferHeight;
	}

	public static void glfwGetMonitorPos(long monitor, int[] xPos, int[] yPos) {
		if (monitor == PrimaryMonitor.INSTANCE.handle) {
			xPos[0] = 0;
			yPos[0] = 0;
		}
	}

	public static void glfwSetClipboardString(long arg0, ByteBuffer arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static GLFWCursorEnterCallback glfwSetCursorEnterCallback(long window, GLFWCursorEnterCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWCursorEnterCallback lastCallback = windowObj.cursorEnterCallback;

		if (callback == null) {
			windowObj.cursorEnterCallback = null;
		} else {
			windowObj.cursorEnterCallback = new GLFWCursorEnterCallback.Container(callback);
		}

		return lastCallback;
	}

	public static void glfwDestroyWindow(long window) {
		MemoryObjectManager.freeObject(window);
	}

	public static void glfwWindowHint(int arg0, int arg1) {
		// NO-OP
	}

	public static PointerBuffer glfwGetMonitors() {
		long pointerSize = Pointer.POINTER_SIZE;
		long memAddress = UnsafeProvider.allocateMemory(Pointer.POINTER_SIZE);
		System.out.printf("monitors mem address 0x%x handle 0x%x pointer size %d\n", memAddress, PrimaryMonitor.INSTANCE.handle, pointerSize);
		PointerBuffer pointerBuffer = new PointerBuffer(memAddress, 1);
		pointerBuffer.put(0, PrimaryMonitor.INSTANCE.handle);

		return pointerBuffer;
	}

	public static void glfwSetWindowIcon(long arg0, GLFWImage.Buffer arg1) {
		// NO-OP
	}

	public static GLFWWindowSizeCallback glfwSetWindowSizeCallback(long window, GLFWWindowSizeCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWWindowSizeCallback lastCallback = windowObj.windowSizeCallback;

		if (callback == null) {
			windowObj.windowSizeCallback = null;
		} else {
			windowObj.windowSizeCallback = new GLFWWindowSizeCallback.Container(callback);
		}

		return lastCallback;
	}

	public static long glfwGetPrimaryMonitor() {
		return PrimaryMonitor.INSTANCE.handle;
	}

	public static GLFWMonitorCallback glfwSetMonitorCallback(GLFWMonitorCallbackI monitorCallback) {
		GLFWMonitorCallback lastCallback = GLFW.GLFW_MONITOR_CALLBACK;

		if (monitorCallback == null) {
			GLFW.GLFW_MONITOR_CALLBACK = null;
		} else {
			GLFW.GLFW_MONITOR_CALLBACK = new GLFWMonitorCallback.Container(monitorCallback);
		}

		return lastCallback;
	}

	public static void glfwSetWindowMonitor(long window, long monitor, int xpos, int ypos, int width, int height, int refreshRate) {
		// NO-OP
	}

	public static void glfwSetCursorPos(long arg0, double arg1, double arg2) {
		// NO-OP
	}

	public static int glfwGetKey(long window, int key) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		return windowObj.keyStates[key];
	}

	public static GLFWMouseButtonCallback glfwSetMouseButtonCallback(long window, GLFWMouseButtonCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWMouseButtonCallback lastCallback = windowObj.mouseButtonCallback;

		if (callback == null) {
			windowObj.mouseButtonCallback = null;
		} else {
			windowObj.mouseButtonCallback = new GLFWMouseButtonCallback.Container(callback);
		}

		return lastCallback;
	}

	public static GLFWKeyCallback glfwSetKeyCallback(long window, GLFWKeyCallbackI callback) {
		Window windowObj = MemoryObjectManager.retrieve(window);

		GLFWKeyCallback lastCallback = windowObj.keyCallback;

		if (callback == null) {
			windowObj.keyCallback = null;
		} else {
			windowObj.keyCallback = new GLFWKeyCallback.Container(callback);
		}

		return lastCallback;
	}

	public static void glfwSwapBuffers(long arg0) {
		Renderer.endFrame();
	}
}
