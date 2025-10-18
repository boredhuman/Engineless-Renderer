package org.lwjgl.stb;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class STBISkipCallback extends Callback implements STBISkipCallbackI {

	public STBISkipCallback(long address) {
		super(address);
	}

	public static STBISkipCallback create(STBISkipCallbackI callback) {
		return new Container(callback);
	}

	public static class Container extends STBISkipCallback {

		public Throwable lastFree;
		public final STBISkipCallbackI callback;

		public Container(STBISkipCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public void invoke(long arg0, int arg1) {
			this.callback.invoke(arg0, arg1);
		}
	}
}
