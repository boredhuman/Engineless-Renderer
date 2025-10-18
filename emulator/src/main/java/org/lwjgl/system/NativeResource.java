package org.lwjgl.system;

public interface NativeResource extends AutoCloseable {

	default void close() {
		this.free();
	}

	void free();

}
