package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Arrays;

public class UniformMatrix4x4 extends AbstractUniform {
	public final float[] live_matrix = new float[16];
	public final float[] matrix = new float[16];
	public final FloatBuffer dataView;

	public UniformMatrix4x4() {
		super(16 * 4);
		this.dataView = ByteBuffer.wrap(this.data).order(ByteOrder.nativeOrder()).asFloatBuffer();
	}

	public void set(FloatBuffer src) {
		src.get(this.matrix);
		this.dataView.put(this.matrix);
		this.dataView.position(0);
	}

	@Override
	public boolean isDirty() {
		return !Arrays.equals(this.live_matrix, this.matrix);
	}

	@Override
	public void update() {
		System.arraycopy(this.matrix, 0, this.live_matrix, 0, 16);
	}

	@Override
	public int uniformType() {
		return UniformTypes.MAT4;
	}
}
