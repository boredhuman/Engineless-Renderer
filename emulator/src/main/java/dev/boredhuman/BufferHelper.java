package dev.boredhuman;

import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class BufferHelper {
	public static final long ADDRESS;
	public static final long MARK;
	public static final long POSITION;
	public static final long LIMIT;
	public static final long CAPACITY;
	public static final Class<? extends ByteBuffer> BYTE_BUFFER;
	public static final Class<? extends IntBuffer> INT_BUFFER;
	public static final Class<? extends FloatBuffer> FLOAT_BUFFER;

	static {
		try {
			Unsafe unsafe = UnsafeProvider.UNSAFE;

			ByteBuffer bb = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder());
			BYTE_BUFFER = bb.getClass();
			INT_BUFFER = bb.asIntBuffer().getClass();
			FLOAT_BUFFER = bb.asFloatBuffer().getClass();

			Field bufferAddress = Buffer.class.getDeclaredField("address");
			Field bufferMark = Buffer.class.getDeclaredField("mark");
			Field bufferPosition = Buffer.class.getDeclaredField("position");
			Field bufferLimit = Buffer.class.getDeclaredField("limit");
			Field bufferCapacity = Buffer.class.getDeclaredField("capacity");

			ADDRESS = unsafe.objectFieldOffset(bufferAddress);
			MARK = unsafe.objectFieldOffset(bufferMark);
			POSITION = unsafe.objectFieldOffset(bufferPosition);
			LIMIT = unsafe.objectFieldOffset(bufferLimit);
			CAPACITY = unsafe.objectFieldOffset(bufferCapacity);
		} catch (Throwable err) {
			throw new RuntimeException("Failed to build buffer helper", err);
		}
	}

	public static long getBaseAddress(Buffer buffer) {
		return UnsafeProvider.UNSAFE.getLong(buffer, BufferHelper.ADDRESS);
	}

	@SuppressWarnings("unchecked")
	public static <T> T createBuffer(Class<T> bufferClass, long address, int capacity) {
		try {
			Unsafe unsafe = UnsafeProvider.UNSAFE;

			T buffer = (T) unsafe.allocateInstance(bufferClass);

			unsafe.putLong(buffer, BufferHelper.ADDRESS, address);
			unsafe.putInt(buffer, BufferHelper.CAPACITY, capacity);
			unsafe.putInt(buffer, BufferHelper.LIMIT, capacity);
			unsafe.putInt(buffer, BufferHelper.POSITION, 0);
			unsafe.putInt(buffer, BufferHelper.MARK, -1);

			return buffer;
		} catch (Throwable err) {
			throw new RuntimeException("Failed to create bytebuffer", err);
		}
	}
}
