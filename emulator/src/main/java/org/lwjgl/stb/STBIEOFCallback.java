package org.lwjgl.stb;

import dev.boredhuman.MemoryObjectManager;
import org.lwjgl.system.Callback;

public abstract class STBIEOFCallback extends Callback implements STBIEOFCallbackI {

	public STBIEOFCallback(long address) {
		super(address);
	}

	public static STBIEOFCallback create(STBIEOFCallbackI callback) {
		return new Container(callback);
	}

	public static class Container extends STBIEOFCallback {

		public final STBIEOFCallbackI callback;

		public Container(STBIEOFCallbackI callback) {
			super(MemoryObjectManager.store(callback));
			this.callback = callback;
		}

		@Override
		public int invoke(long arg0) {
			return this.callback.invoke(arg0);
		}
	}

}
