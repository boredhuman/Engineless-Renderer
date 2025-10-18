package org.lwjgl.glfw;

import dev.boredhuman.UnsafeProvider;
import org.lwjgl.system.Pointer;

import java.util.Iterator;
import java.util.stream.IntStream;

import org.lwjgl.system.StructBuffer;

public class GLFWVidMode extends Pointer.Default {

	public GLFWVidMode(long address) {
		super(address);
	}

	public int width() {
		return UnsafeProvider.UNSAFE.getInt(this.address);
	}

	public int height() {
		return UnsafeProvider.UNSAFE.getInt(this.address + 4L);
	}

	public int redBits() {
		return UnsafeProvider.UNSAFE.getInt(this.address + 8L);
	}

	public int greenBits() {
		return UnsafeProvider.UNSAFE.getInt(this.address + 12L);
	}

	public int blueBits() {
		return UnsafeProvider.UNSAFE.getInt(this.address + 16L);
	}

	public int refreshRate() {
		return UnsafeProvider.UNSAFE.getInt(this.address + 20L);
	}

	// Lorg/lwjgl/system/StructBuffer<Lorg/lwjgl/glfw/GLFWVidMode;Lorg/lwjgl/glfw/GLFWVidMode$Buffer;>;
	public static class Buffer extends StructBuffer {

		public Buffer(int capacity) {
			this(UnsafeProvider.allocateMemory(capacity * 24L), capacity);
		}

		public Buffer(long address, int capacity) {
			super(address, capacity);
		}

		public int width() {
			return UnsafeProvider.UNSAFE.getInt(this.address);
		}

		public int height() {
			return UnsafeProvider.UNSAFE.getInt(this.address + 4L);
		}

		public int redBits() {
			return UnsafeProvider.UNSAFE.getInt(this.address + 8L);
		}

		public int greenBits() {
			return UnsafeProvider.UNSAFE.getInt(this.address + 12L);
		}

		public int blueBits() {
			return UnsafeProvider.UNSAFE.getInt(this.address + 16L);
		}
	
		public int refreshRate() {
			return UnsafeProvider.UNSAFE.getInt(this.address + 20L);
		}
	
		public Iterator<GLFWVidMode> iterator() {
			return IntStream.range(0, this.capacity).mapToObj(i -> new GLFWVidMode(this.address + (long) i * this.sizeOf())).iterator();
		}

		@Override
		public int sizeOf() {
			return 6 * 4;
		}
	}

}
