package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class UniformVec3 extends AbstractUniform {
	private float live_x;
	private float live_y;
	private float live_z;
	private float x;
	private float y;
	private float z;
	public final FloatBuffer dataView;

	public UniformVec3() {
		super(12);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asFloatBuffer();
	}

	public void set(float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.dataView.put(0, this.x);
		this.dataView.put(1, this.y);
		this.dataView.put(2, this.z);
	}

	@Override
	public void update() {
		this.live_x = this.x;
		this.live_y = this.y;
		this.live_z = this.z;
	}

	@Override
	public boolean isDirty() {
		return this.live_x != this.x || this.live_y != this.y || this.live_z != this.z;
	}

	@Override
	public int uniformType() {
		return UniformTypes.VEC3;
	}
}
