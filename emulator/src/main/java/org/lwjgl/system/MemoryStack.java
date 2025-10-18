package org.lwjgl.system;

import java.nio.ByteOrder;
import java.nio.IntBuffer;

import dev.boredhuman.BufferHelper;
import dev.boredhuman.IntStack;
import dev.boredhuman.UnsafeProvider;
import dev.boredhuman.Util;
import org.lwjgl.PointerBuffer;
import java.nio.ByteBuffer;

public class MemoryStack extends Pointer.Default implements AutoCloseable {

	private static final ThreadLocal<MemoryStack> MEMORY_STACK_THREAD_LOCAL = ThreadLocal.withInitial(MemoryStack::new);

	private int offset;
	private final IntStack stack = new IntStack();

	public MemoryStack() {
		super(UnsafeProvider.allocateMemory(1024 * 16));
	}

	public void close() {
		this.offset = this.stack.pop();
	}

	public PointerBuffer mallocPointer(int size) {
		return new PointerBuffer(this.nmalloc(size * Pointer.POINTER_SIZE, Pointer.POINTER_SIZE), size);
	}

	public long nmalloc(int size) {
		int offset = this.offset;
		this.offset += size;

		return this.address + offset;
	}

	/**
	 *
	 * @param size amount to allocate
	 * @param alignment alignment for said allocation
	 * @return address of allocated memory
	 */
	public long nmalloc(int size, int alignment) {
		int offset = this.offset;

		long memoryStart = this.address + offset;
		long startAligned = Util.align(memoryStart, alignment);

		long padding = startAligned - memoryStart;

		this.offset += (int) (padding + size);

		return startAligned;
	}

	public void push() {
		this.stack.push(this.offset);
	}

	public static MemoryStack stackPush() {
		MemoryStack memoryStack = MemoryStack.MEMORY_STACK_THREAD_LOCAL.get();

		memoryStack.push();

		return memoryStack;
	}

	public ByteBuffer malloc(int capacity) {
		long start = this.address + this.offset;
		this.offset += capacity;

		return BufferHelper.createBuffer(BufferHelper.BYTE_BUFFER, start, capacity).order(ByteOrder.nativeOrder());
	}

	public IntBuffer mallocInt(int capacity) {
		return BufferHelper.createBuffer(BufferHelper.INT_BUFFER, this.nmalloc(capacity * 4, 4), capacity);
	}
}
