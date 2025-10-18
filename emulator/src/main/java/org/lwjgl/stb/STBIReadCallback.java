package org.lwjgl.stb;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class STBIReadCallback extends Callback implements STBIReadCallbackI {

	public STBIReadCallback(long address) {
		super(address);
	}

	public static STBIReadCallback create(STBIReadCallbackI callback) {
		return new Container(callback);
	}

	public static class Container extends STBIReadCallback {

		private Throwable lastFree;
		public final STBIReadCallbackI callback;

		public Container(STBIReadCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public int invoke(long arg0, long arg1, int arg2) {
			return this.callback.invoke(arg0, arg1, arg2);
		}
	}

}
