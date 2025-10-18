package org.lwjgl.system;

import dev.boredhuman.BufferHelper;
import dev.boredhuman.UnsafeProvider;

import java.nio.IntBuffer;
import java.nio.FloatBuffer;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class MemoryUtil {

	public static IntBuffer memAllocInt(int size) {
		return BufferHelper.createBuffer(BufferHelper.INT_BUFFER, UnsafeProvider.allocateMemory(size * 4L), size);
	}

	public static void memPutInt(long address, int value) {
		UnsafeProvider.UNSAFE.putInt(address, value);
	}

	public static void memSet(long address, int value, long size) {
		UnsafeProvider.UNSAFE.setMemory(address, size, (byte) (value & 0xFF));
	}

	public static int memGetInt(long address) {
		return UnsafeProvider.UNSAFE.getInt(address);
	}

	public static long nmemCalloc(long num, long size) {
		long totalSize = num * size;

		long address = UnsafeProvider.allocateMemory(totalSize);
		UnsafeProvider.UNSAFE.setMemory(address, totalSize, (byte) 0);

		return address;
	}

	public static long nmemAlloc(long size) {
		return UnsafeProvider.allocateMemory(size);
	}

	public static byte memGetByte(long address) {
		return UnsafeProvider.UNSAFE.getByte(address);
	}

	public static String memUTF8(long address) {
		int i = 0;
		while (MemoryUtil.memGetByte(address + i) != 0) {
			i++;
		}

		if (i == 0) {
			return "";
		}

		return MemoryUtil.memUTF8(address, i);
	}

	public static String memUTF8(long address, int length) {
		byte[] buf = new byte[length];

		MemoryUtil.memByteBuffer(address, buf.length).get(buf);

		return new String(buf, StandardCharsets.UTF_8);
	}

	public static ByteBuffer memAlloc(int size) {
		return BufferHelper.createBuffer(BufferHelper.BYTE_BUFFER, UnsafeProvider.allocateMemory(size), size);
	}

	public static void memFree(Buffer buffer) {
		UnsafeProvider.freeMemory(BufferHelper.getBaseAddress(buffer));
	}

	public static void memCopy(long src, long dst, long size) {
		UnsafeProvider.UNSAFE.copyMemory(src, dst, size);
	}

	public static void memPutByte(long address, byte value) {
		UnsafeProvider.UNSAFE.putByte(address, value);
	}

	public static FloatBuffer memAllocFloat(int size) {
		return BufferHelper.createBuffer(BufferHelper.FLOAT_BUFFER, UnsafeProvider.allocateMemory(size * 4L), size);
	}

	public static void nmemFree(long address) {
		UnsafeProvider.freeMemory(address);
	}

	public static ByteBuffer memByteBuffer(long address, int size) {
		return BufferHelper.createBuffer(BufferHelper.BYTE_BUFFER, address, size);
	}

	public static long memAddress(ByteBuffer buffer) {
		if (buffer == null) {
			return 0L;
		}
		return BufferHelper.getBaseAddress(buffer) + buffer.position();
	}

	public static long memAddress(IntBuffer buffer) {
		if (buffer == null) {
			return 0L;
		}
		return BufferHelper.getBaseAddress(buffer) + buffer.position() * 4L;
	}

	public static String memASCII(long address) {
		int length = 0;

		while (MemoryUtil.memGetByte(address + length) != 0) {
			length++;
		}

		byte[] stringBuf = new byte[length];
		for (int i = 0; i < length; i++) {
			stringBuf[i] = MemoryUtil.memGetByte(address);
		}

		return new String(stringBuf, 0, 0, length);
	}

	public static String memASCII(ByteBuffer buffer, int length) {
		int position = buffer.position();

		byte[] stringBuf = new byte[length];

		buffer.get(stringBuf, 0, length);
		buffer.position(position);

		return new String(stringBuf, 0, 0, length);
	}

	public static ByteBuffer memRealloc(ByteBuffer existing, int size) {
		if (existing == null) {
			return MemoryUtil.memAlloc(size);
		} else {
			int newPosition = Math.min(existing.position(), size);
			ByteBuffer buf = BufferHelper.createBuffer(BufferHelper.BYTE_BUFFER, UnsafeProvider.reallocateMemory(BufferHelper.getBaseAddress(existing), size), size);
			buf.position(newPosition);
			return buf;
		}
	}

	public static class LazyInit {
		@SuppressWarnings("InstantiationOfUtilityClass")
		public static final MemoryManage.DebugAllocator ALLOCATOR = new MemoryManage.DebugAllocator();
	}
}
