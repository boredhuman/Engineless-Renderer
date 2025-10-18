package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class UniformFloat extends AbstractUniform {
	private float live_x;
	private float x;
	public final FloatBuffer dataView;

	public UniformFloat() {
		super(4);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asFloatBuffer();
	}

	public void set(float x) {
		this.x = x;
		this.dataView.put(0, x);
	}

	@Override
	public boolean isDirty() {
		return this.live_x != this.x;
	}

	@Override
	public void update() {
		this.live_x = this.x;
	}

	@Override
	public int uniformType() {
		return UniformTypes.FLOAT;
	}
}
