package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Pointer;

public abstract class GLFWDropCallback extends Callback implements GLFWDropCallbackI {

	public GLFWDropCallback(long address) {
		super(address);
	}

	public static String getName(long names, int index) {
		return MemoryUtil.memUTF8(names + (long) Pointer.POINTER_SIZE * index);
	}

	public static class Container extends GLFWDropCallback {

		private final GLFWDropCallbackI callback;

		public Container(GLFWDropCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, int arg1, long arg2) {
			this.callback.invoke(arg0, arg1, arg2);
		}
	}
}
