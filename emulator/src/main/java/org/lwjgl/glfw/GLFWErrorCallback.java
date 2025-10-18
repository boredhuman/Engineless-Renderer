package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWErrorCallback extends Callback implements GLFWErrorCallbackI {

	public GLFWErrorCallback(long address) {
		super(address);
	}

	public static GLFWErrorCallback create(GLFWErrorCallbackI arg0) {
		return new Container(arg0);
	}

	public static class Container extends GLFWErrorCallback {

		private final GLFWErrorCallbackI callback;

		public Container(GLFWErrorCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(int arg0, long arg1) {
			this.callback.invoke(arg0, arg1);
		}
	}
}
