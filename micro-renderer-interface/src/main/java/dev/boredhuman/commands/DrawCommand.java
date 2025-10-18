package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class DrawCommand implements ICommand {
	/**
	 * {@link dev.boredhuman.types.TopologyTypes}
	 */
	public int topology;
	public int count;
	public int first;
	/**
	 * {@link dev.boredhuman.types.PrimitiveTypes}
	 */
	public int elementType;
	public int colorTexture;
	public int depthTexture;
	public int program;
	public int renderPipeline;
	public int attributesDefinition;
	public int elementBufferIdentifier;
	public int[] buffers;
	/**
	 * Up to 8 texture and samplers
	 */
	public int[] textures;
	public int[] samplers;

	@Override
	public int type() {
		return CommandTypes.DRAW;
	}
}
