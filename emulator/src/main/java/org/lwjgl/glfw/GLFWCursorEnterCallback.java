package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWCursorEnterCallback extends Callback implements GLFWCursorEnterCallbackI {

	public GLFWCursorEnterCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWCursorEnterCallback {

		private final GLFWCursorEnterCallbackI callback;

		public Container(GLFWCursorEnterCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, boolean arg1) {
			this.callback.invoke(arg0, arg1);
		}
	}
}
