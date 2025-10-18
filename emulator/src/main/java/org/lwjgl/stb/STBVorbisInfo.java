package org.lwjgl.stb;

import org.lwjgl.system.NativeResource;
import org.lwjgl.system.Pointer;
import org.lwjgl.system.MemoryStack;

public class STBVorbisInfo extends Pointer.Default implements NativeResource {

	public STBVorbisInfo(long address) {
		super(address);
	}

	public long address() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public int channels() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static STBVorbisInfo mallocStack(MemoryStack arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public int sample_rate() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public void free() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
