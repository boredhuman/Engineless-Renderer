package org.lwjgl.system;

import dev.boredhuman.MemoryObjectManager;

public abstract class Callback implements Pointer, NativeResource {

	protected final long address;

	public Callback(long address) {
		this.address = address;
	}

	public Callback() {
		this.address = MemoryObjectManager.store(this);
	}

	public void free() {
		MemoryObjectManager.freeObject(this.address);
	}

	@Override
	public long address() {
		return this.address;
	}
}
