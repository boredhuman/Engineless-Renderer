package org.lwjgl.glfw;

import org.lwjgl.system.NativeResource;
import org.lwjgl.system.Pointer;
import java.util.Iterator;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.StructBuffer;
import java.nio.ByteBuffer;

public class GLFWImage extends Pointer.Default implements NativeResource {

	public GLFWImage(long address) {
		super(address);
	}

	public long address() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static Buffer mallocStack(int arg0, MemoryStack arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public void free() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	// Lorg/lwjgl/system/StructBuffer<Lorg/lwjgl/glfw/GLFWImage;Lorg/lwjgl/glfw/GLFWImage$Buffer;>;Lorg/lwjgl/system/NativeResource;
	public static class Buffer extends StructBuffer implements NativeResource {

		public Buffer(long address, int capacity) {
			super(address, capacity);
		}

		public Buffer pixels(ByteBuffer arg0) {
			throw new UnsupportedOperationException("Not implemented yet!");
		}
	
		public void free() {
			throw new UnsupportedOperationException("Not implemented yet!");
		}
	
		public Buffer width(int arg0) {
			throw new UnsupportedOperationException("Not implemented yet!");
		}
	
		public long address() {
			throw new UnsupportedOperationException("Not implemented yet!");
		}
	
		public Buffer height(int arg0) {
			throw new UnsupportedOperationException("Not implemented yet!");
		}
	
		@SuppressWarnings("rawtypes")
		public Iterator iterator() {
			throw new UnsupportedOperationException("Not implemented yet!");
		}

		@Override
		public int sizeOf() {
			throw new UnsupportedOperationException("Not implemented yet!");
		}
	}

}
