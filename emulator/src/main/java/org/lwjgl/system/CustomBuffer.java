package org.lwjgl.system;

import java.nio.BufferOverflowException;

// <SELF:Lorg/lwjgl/system/CustomBuffer<TSELF;>;>Lorg/lwjgl/system/Pointer$Default;
public abstract class CustomBuffer<T extends CustomBuffer<T>> extends Pointer.Default {

	protected int position;
	protected final int limit;
	protected final int capacity;

	public CustomBuffer(long address, int capacity) {
		super(address);
		this.limit = capacity;
		this.capacity = capacity;
	}

	public int remaining() {
		return this.limit - this.position;
	}

	public int limit() {
		return this.limit;
	}

	@SuppressWarnings("unchecked")
	public T position(int position) {
		this.position = position;

		return (T) this;
	}

	public long address0() {
		return this.address;
	}

	public abstract int sizeOf();

	public int bump() {
		if (this.position < this.limit) {
			return this.position++;
		}
		throw new BufferOverflowException();
	}
}
