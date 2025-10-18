package org.lwjgl;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class BufferUtils {

	public static ByteBuffer createByteBuffer(int capacity) {
		return ByteBuffer.allocate(capacity).order(ByteOrder.nativeOrder());
	}

}
