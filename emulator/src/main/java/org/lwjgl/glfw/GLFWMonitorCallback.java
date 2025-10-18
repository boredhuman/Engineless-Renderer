package org.lwjgl.glfw;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class GLFWMonitorCallback extends Callback implements GLFWMonitorCallbackI {

	public GLFWMonitorCallback(long address) {
		super(address);
	}

	public static class Container extends GLFWMonitorCallback {
		private final GLFWMonitorCallbackI instance;

		public Container(GLFWMonitorCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.instance = callback;
		}

		@Override
		public void invoke(long arg0, int arg1) {
			this.instance.invoke(arg0, arg1);
		}
	}
}
