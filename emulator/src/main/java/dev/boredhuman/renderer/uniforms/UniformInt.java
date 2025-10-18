package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public class UniformInt extends AbstractUniform {
	private int live_x;
	private int x;
	private final IntBuffer dataView;

	public UniformInt() {
		super(4);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asIntBuffer();
	}

	public void set(int x) {
		this.x = x;
		this.dataView.put(0, x);
	}

	@Override
	public boolean isDirty() {
		return this.live_x != this.x;
	}

	public int get() {
		return this.x;
	}

	@Override
	public void update() {
		this.live_x = this.x;
	}

	@Override
	public int uniformType() {
		return UniformTypes.INT;
	}
}
