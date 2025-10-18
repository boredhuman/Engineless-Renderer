package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWScrollCallback extends Callback implements GLFWScrollCallbackI {

	public GLFWScrollCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWScrollCallback {

		private final GLFWScrollCallbackI callback;

		public Container(GLFWScrollCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, double arg1, double arg2) {
			this.callback.invoke(arg0, arg1, arg2);
		}
	}
}
