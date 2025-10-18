package org.lwjgl.openal;

import java.nio.IntBuffer;
import java.nio.ByteBuffer;

public class ALC10 {

	public static long alcOpenDevice(ByteBuffer arg0) {
		// TODO: Sound
		return 0L;
	}

	public static int alcGetInteger(long arg0, int arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static boolean alcMakeContextCurrent(long arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void alcDestroyContext(long arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static long alcCreateContext(long arg0, IntBuffer arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static boolean alcCloseDevice(long arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void alcGetIntegerv(long arg0, int arg1, IntBuffer arg2) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static int alcGetError(long arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
