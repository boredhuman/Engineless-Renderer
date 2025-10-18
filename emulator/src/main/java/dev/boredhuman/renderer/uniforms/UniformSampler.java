package dev.boredhuman.renderer.uniforms;

import dev.boredhuman.types.UniformTypes;

public class UniformSampler extends UniformInt {

	@Override
	public int uniformType() {
		return UniformTypes.SAMPLER_2D;
	}
}