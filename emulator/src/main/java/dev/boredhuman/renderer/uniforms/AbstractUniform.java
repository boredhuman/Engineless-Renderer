package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformUpdate;

public abstract class AbstractUniform {
	public final byte[] data;
	public int identifier;
	public int index = 0;

	public AbstractUniform(int size) {
		this.data = new byte[size];
	}

	public void copy(UniformUpdate uniformUpdate) {
		byte[] dataCopy = new byte[this.data.length];
		System.arraycopy(this.data, 0, dataCopy, 0, this.data.length);

		uniformUpdate.data = dataCopy;
	}

	public void setidentifier(int identifier) {
		this.identifier = identifier;
	}

	public abstract boolean isDirty();

	public abstract void update();

	public abstract int uniformType();
}
