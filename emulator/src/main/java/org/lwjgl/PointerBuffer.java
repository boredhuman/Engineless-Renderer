package org.lwjgl;

import dev.boredhuman.BufferHelper;
import dev.boredhuman.UnsafeProvider;
import org.lwjgl.system.CustomBuffer;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Pointer;

import java.nio.FloatBuffer;
import java.nio.ByteBuffer;

// Lorg/lwjgl/system/CustomBuffer<Lorg/lwjgl/PointerBuffer;>;Ljava/lang/Comparable<Lorg/lwjgl/PointerBuffer;>;
public class PointerBuffer extends CustomBuffer<PointerBuffer> implements Comparable<PointerBuffer> {
	public PointerBuffer(long address, int capacity) {
		super(address, capacity);
	}

	public PointerBuffer put(int index, long value) {
		if (Pointer.POINTER_SIZE == 8) {
			UnsafeProvider.UNSAFE.putLong(this.address + index * 8L, value);
		} else {
			UnsafeProvider.UNSAFE.putInt(this.address + index * 4L, (int) value);
		}

		return this;
	}

	public void put(long value) {
		if (Pointer.POINTER_SIZE == 8) {
			UnsafeProvider.UNSAFE.putLong(this.address + this.bump() * 8L, value);
		} else {
			UnsafeProvider.UNSAFE.putInt(this.address + this.bump() * 4L, (int) value);
		}
	}

	public PointerBuffer put(ByteBuffer byteBuffer) {
		this.put(MemoryUtil.memAddress(byteBuffer));
		return this;
	}

	public FloatBuffer getFloatBuffer(int index, int size) {
		return BufferHelper.createBuffer(BufferHelper.FLOAT_BUFFER, this.get(index), size);
	}

	public long get() {
		return this.get(this.bump());
	}

	public PointerBuffer getPointerBuffer(int size) {
		return new PointerBuffer(this.get(), size);
	}

	public long get(int offset) {
		if (Pointer.POINTER_SIZE == 8) {
			return UnsafeProvider.UNSAFE.getLong(this.address + offset * 8L);
		} else {
			return UnsafeProvider.UNSAFE.getInt(this.address + offset * 4L);
		}
	}

	public int compareTo(PointerBuffer that) {
		int firstLowerLimit = this.position + Math.min(this.remaining(), that.remaining());
		for (int i = this.position, j = that.position; i < firstLowerLimit; i++, j++) {
			long v1 = this.get(i);
			long v2 = that.get(j);

			int comparison = Long.compare(v1, v2);
			if (comparison == 0) {
				continue;
			}

			return comparison;
		}

		return this.remaining() - that.remaining();
	}

	@Override
	public int sizeOf() {
		return Pointer.POINTER_SIZE;
	}
}
