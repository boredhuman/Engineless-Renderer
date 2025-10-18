package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWMouseButtonCallback extends Callback implements GLFWMouseButtonCallbackI {

	public GLFWMouseButtonCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWMouseButtonCallback {

		private final GLFWMouseButtonCallbackI callback;

		public Container(GLFWMouseButtonCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, int arg1, int arg2, int arg3) {
			this.callback.invoke(arg0, arg1, arg2, arg3);
		}
	}
}
