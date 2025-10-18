package dev.boredhuman;

import dev.boredhuman.types.client.KeyUpdate;
import org.lwjgl.glfw.GLFWCharModsCallback;
import org.lwjgl.glfw.GLFWCursorEnterCallback;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWDropCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.glfw.GLFWWindowFocusCallback;
import org.lwjgl.glfw.GLFWWindowPosCallback;
import org.lwjgl.glfw.GLFWWindowSizeCallback;


public class Window {
	public GLFWCursorEnterCallback cursorEnterCallback;
	public GLFWWindowSizeCallback windowSizeCallback;
	public GLFWMouseButtonCallback mouseButtonCallback;
	public GLFWKeyCallback keyCallback;
	public GLFWCharModsCallback charModsCallback;
	public GLFWDropCallback dropCallback; // not implemented atm
	public GLFWWindowPosCallback windowPosCallback; // not implemented atm
	public GLFWWindowFocusCallback windowFocusCallback;
	public GLFWFramebufferSizeCallback framebufferSizeCallback;
	public GLFWCursorPosCallback cursorPosCallback;
	public GLFWScrollCallback scrollCallback;

	public final byte[] keyStates = new byte[512];

	public final int width;
	public final int height;
	// TODO: HDPI might have double framebuffer dimensions ?
	public final int framebufferWidth;
	public final int framebufferHeight;
	public CharSequence title;
	public final long monitor;
	public final long share;
	public int xPos;
	public int yPos;

	public Window(int width, int height, CharSequence title, long monitor, long share) {
		this.width = width;
		this.height = height;
		this.title = title;
		this.monitor = monitor;
		this.share = share;

		this.framebufferWidth = width;
		this.framebufferHeight = height;
	}

	// TODO: Support sticky keys
	public void handleKeyUpdate(KeyUpdate keyUpdate) {
		if (keyUpdate.key < 0 || keyUpdate.key >= this.keyStates.length) {
			return;
		}

		if (keyUpdate.action != GLFWConstants.GLFW_PRESS && keyUpdate.action != GLFWConstants.GLFW_RELEASE) {
			return;
		}

		this.keyStates[keyUpdate.key] = (byte) keyUpdate.action;
	}
}
