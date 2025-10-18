package dev.boredhuman.renderer.objects;

import dev.boredhuman.renderer.uniforms.AbstractUniform;

public class UniformObject {
	public final String name;
	public final String type;
	public final int identifier;
	public int pipelineStages;
	public final AbstractUniform handle;

	public UniformObject(String name, String type, int identifier, int pipelineStages, AbstractUniform handle) {
		this.name = name;
		this.type = type;
		this.identifier = identifier;
		this.pipelineStages = pipelineStages;
		this.handle = handle;
	}
}
