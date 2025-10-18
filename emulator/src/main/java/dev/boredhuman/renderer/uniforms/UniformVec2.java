package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class UniformVec2 extends AbstractUniform {
	private float live_x;
	private float live_y;
	private float x;
	private float y;
	public final FloatBuffer dataView;

	public UniformVec2() {
		super(8);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asFloatBuffer();
	}

	public void set(float x, float y) {
		this.x = x;
		this.y = y;
		this.dataView.put(0, this.x);
		this.dataView.put(1, this.y);
	}

	@Override
	public void update() {
		this.live_x = this.x;
		this.live_y = this.y;
	}

	@Override
	public boolean isDirty() {
		return this.live_x != this.x || this.live_y != this.y;
	}

	@Override
	public int uniformType() {
		return UniformTypes.VEC2;
	}
}
