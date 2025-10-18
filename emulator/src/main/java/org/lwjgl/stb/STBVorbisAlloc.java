package org.lwjgl.stb;

import org.lwjgl.system.NativeResource;
import org.lwjgl.system.Pointer;

public class STBVorbisAlloc extends Pointer.Default implements NativeResource {

	public STBVorbisAlloc(long address) {
		super(address);
	}

	public long address() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public void free() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
