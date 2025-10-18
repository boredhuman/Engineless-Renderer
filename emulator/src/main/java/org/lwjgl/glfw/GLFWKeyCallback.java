package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWKeyCallback extends Callback implements GLFWKeyCallbackI {

	public GLFWKeyCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWKeyCallback {

		public final GLFWKeyCallbackI callback;

		public Container(GLFWKeyCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, int arg1, int arg2, int arg3, int arg4) {
			this.callback.invoke(arg0, arg1, arg2, arg3, arg4);
		}
	}
}
