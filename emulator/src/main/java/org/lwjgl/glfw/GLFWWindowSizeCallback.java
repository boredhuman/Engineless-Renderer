package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWWindowSizeCallback extends Callback implements GLFWWindowSizeCallbackI {

	public GLFWWindowSizeCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWWindowSizeCallback {

		private final GLFWWindowSizeCallbackI callback;

		public Container(GLFWWindowSizeCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, int arg1, int arg2) {
			this.callback.invoke(arg0, arg1, arg2);
		}
	}
}
