package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWCursorPosCallback extends Callback implements GLFWCursorPosCallbackI {

	public GLFWCursorPosCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWCursorPosCallback {

		private final GLFWCursorPosCallbackI callback;

		public Container(GLFWCursorPosCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, double arg1, double arg2) {
			this.callback.invoke(arg0, arg1, arg2);
		}
	}
}
