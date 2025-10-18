package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWWindowFocusCallback extends Callback implements GLFWWindowFocusCallbackI {

	public GLFWWindowFocusCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWWindowFocusCallback {

		public final GLFWWindowFocusCallbackI callback;

		public Container(GLFWWindowFocusCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, boolean arg1) {
			this.callback.invoke(arg0, arg1);
		}
	}
}
