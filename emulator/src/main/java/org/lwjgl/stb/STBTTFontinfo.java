package org.lwjgl.stb;

import org.lwjgl.system.NativeResource;
import org.lwjgl.system.Pointer;

public class STBTTFontinfo extends Pointer.Default implements NativeResource {

	public STBTTFontinfo(long address) {
		super(address);
	}

	public static STBTTFontinfo malloc() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public void free() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public long address() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
