package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public class UniformIVec3 extends AbstractUniform {
	private int live_x;
	private int live_y;
	private int live_z;
	private int x;
	private int y;
	private int z;
	public final IntBuffer dataView;

	public UniformIVec3() {
		super(12);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asIntBuffer();
	}

	public void set(int x, int y, int z) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.dataView.put(0, x);
		this.dataView.put(1, y);
		this.dataView.put(2, z);
	}

	@Override
	public boolean isDirty() {
		return this.live_x != this.x || this.live_y != this.y || this.live_z != this.z;
	}

	@Override
	public void update() {
		this.live_x = this.x;
		this.live_y = this.y;
		this.live_z = this.z;
	}

	@Override
	public int uniformType() {
		return UniformTypes.IVEC3;
	}
}
