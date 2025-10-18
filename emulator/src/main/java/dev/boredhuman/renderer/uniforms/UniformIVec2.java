package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public class UniformIVec2 extends AbstractUniform {
	private int live_x;
	private int live_y;
	private int x;
	private int y;
	public final IntBuffer dataView;

	public UniformIVec2() {
		super(8);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asIntBuffer();
	}

	public void set(int x, int y) {
		this.x = x;
		this.y = y;
		this.dataView.put(0, x);
		this.dataView.put(1, y);
	}

	@Override
	public boolean isDirty() {
		return this.live_x != this.x || this.live_y != this.y;
	}

	@Override
	public void update() {
		this.live_x = this.x;
		this.live_y = this.y;
	}

	@Override
	public int uniformType() {
		return UniformTypes.IVEC2;
	}
}
