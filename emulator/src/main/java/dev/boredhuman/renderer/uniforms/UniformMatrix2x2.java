package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Arrays;

public class UniformMatrix2x2 extends AbstractUniform {
	private final float[] live_matrix = new float[4];
	private final float[] matrix = new float[4];
	private final FloatBuffer dataView;

	public UniformMatrix2x2() {
		super(4 * 4);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asFloatBuffer();
	}

	public void set(FloatBuffer src) {
		src.get(this.matrix);
		this.dataView.put(this.matrix);
		this.dataView.position(0);
	}

	@Override
	public void update() {
		System.arraycopy(this.matrix, 0, this.live_matrix, 0, 4);
	}

	@Override
	public boolean isDirty() {
		return !Arrays.equals(this.live_matrix, this.matrix);
	}

	@Override
	public int uniformType() {
		return UniformTypes.MAT2;
	}
}
