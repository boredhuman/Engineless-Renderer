package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWWindowPosCallback extends Callback implements GLFWWindowPosCallbackI {

	public GLFWWindowPosCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWWindowPosCallback {

		public final GLFWWindowPosCallbackI callback;

		public Container(GLFWWindowPosCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, int arg1, int arg2) {
			this.callback.invoke(arg0, arg1, arg2);
		}
	}
}
