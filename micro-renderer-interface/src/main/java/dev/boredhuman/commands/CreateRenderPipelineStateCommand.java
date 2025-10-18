package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class CreateRenderPipelineStateCommand implements ICommand {
	public int pipelineIdentifier;
	/**
	 * {@link dev.boredhuman.types.RasterizerFlags}
	 */
	public int flags;

	public int viewportX;
	public int viewportY;
	public int viewPortWidth;
	public int viewPortHeight;

	/**
	 * {@link dev.boredhuman.types.raster.BlendFunctions}
	 */
	public int blendEquation;

	/**
	 * {@link dev.boredhuman.types.raster.BlendFactors}
	 */
	public int srcColor;
	public int dstColor;
	public int srcAlpha;
	public int dstAlpha;

	public int scissorX;
	public int scissorY;
	public int scissorWidth;
	public int scissorHeight;

	/**
	 * {@link dev.boredhuman.types.raster.DepthFunctions}
	 */
	public int depthFunc;

	/**
	 * {@link dev.boredhuman.types.LogicOperations}
	 */
	public int logicOp;

	public float depthBiasConstantFactor;
	public float depthBiasSlopeFactor;

	@Override
	public int type() {
		return CommandTypes.CREATE_PIPELINE;
	}
}
