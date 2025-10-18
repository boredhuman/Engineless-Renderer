package org.lwjgl.stb;

import dev.boredhuman.UnsafeProvider;
import org.lwjgl.system.NativeResource;
import org.lwjgl.system.Pointer;
import org.lwjgl.system.MemoryStack;

public class STBIIOCallbacks extends Pointer.Default implements NativeResource {
	public STBIEOFCallbackI eofCallback;
	public STBISkipCallbackI skipCallback;
	public STBIReadCallbackI readCallback;

	public STBIIOCallbacks(long address) {
		super(address);
	}

	public void free() {
		UnsafeProvider.freeMemory(this.address);
	}

	public STBIIOCallbacks eof(STBIEOFCallbackI eofCallback) {
		this.eofCallback = eofCallback;
		if (Pointer.POINTER_SIZE == 8) {
			UnsafeProvider.UNSAFE.putLong(this.address, eofCallback.address());
		} else {
			UnsafeProvider.UNSAFE.putInt(this.address, (int) eofCallback.address());
		}
		return this;
	}

	public STBIIOCallbacks skip(STBISkipCallbackI skipCallback) {
		this.skipCallback = skipCallback;
		if (Pointer.POINTER_SIZE == 8) {
			UnsafeProvider.UNSAFE.putLong(this.address + Pointer.POINTER_SIZE, skipCallback.address());
		} else {
			UnsafeProvider.UNSAFE.putInt(this.address + Pointer.POINTER_SIZE, (int) skipCallback.address());
		}
		return this;
	}

	public STBIIOCallbacks read(STBIReadCallbackI readCallback) {
		this.readCallback = readCallback;
		if (Pointer.POINTER_SIZE == 8) {
			UnsafeProvider.UNSAFE.putLong(this.address + Pointer.POINTER_SIZE * 2, readCallback.address());
		} else {
			UnsafeProvider.UNSAFE.putInt(this.address + Pointer.POINTER_SIZE * 2, (int) readCallback.address());
		}
		return this;
	}

	public static STBIIOCallbacks mallocStack(MemoryStack stack) {
		return new STBIIOCallbacks(stack.nmalloc(Pointer.POINTER_SIZE * 3, Pointer.POINTER_SIZE));
	}
}
