package dev.boredhuman.renderer.state;

import dev.boredhuman.commands.CreateRenderPipelineStateCommand;
import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.types.RasterizerFlags;
import dev.boredhuman.types.ResourceTypes;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class RasterizerState {
	public static GraphicsPipelineState CURRENT_GRAPHICS_STATE;
	private static final Map<GraphicsPipelineState, PipelineAndId> PIPELINES = new LinkedHashMap<>(16, 0.75F, true);
	public static boolean MIGHT_HAVE_CHANGED = false;
	public static GraphicsPipelineState LAST_PIPELINE;
	public static int LAST_PIPELINE_ID = -1;
	public static int PIPELINE_ID = 10;

	public static float CLEAR_COLOR_R = 0F;
	public static float CLEAR_COLOR_G = 0F;
	public static float CLEAR_COLOR_B = 0F;
	public static float CLEAR_COLOR_A = 0F;
	public static float CLEAR_DEPTH = 1F;

	// setup base state
	static {
		GraphicsPipelineState graphicsPipelineState = new GraphicsPipelineState();
		graphicsPipelineState.flags = RasterizerFlags.WRITE_RED | RasterizerFlags.WRITE_GREEN | RasterizerFlags.WRITE_BLUE | RasterizerFlags.WRITE_ALPHA |
			RasterizerFlags.WRITE_DEPTH;

		graphicsPipelineState.srcColor = GLConstants.GL_ONE;
		graphicsPipelineState.srcAlpha = GLConstants.GL_ONE;
		graphicsPipelineState.dstColor = GLConstants.GL_ZERO;
		graphicsPipelineState.dstAlpha = GLConstants.GL_ZERO;
		graphicsPipelineState.blendEquation = GLConstants.GL_FUNC_ADD;

		graphicsPipelineState.depthFunc = GLConstants.GL_LESS;

		graphicsPipelineState.logicOp = GLConstants.GL_COPY;

		RasterizerState.CURRENT_GRAPHICS_STATE = graphicsPipelineState;
	}

	public static void viewport(int x, int y, int width, int height) {
		GraphicsPipelineState graphicsPipelineState = RasterizerState.CURRENT_GRAPHICS_STATE;

		graphicsPipelineState.viewportX = x;
		graphicsPipelineState.viewportY = y;
		graphicsPipelineState.viewPortWidth = width;
		graphicsPipelineState.viewPortHeight = height;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void clearColor(float red, float green, float blue, float alpha) {
		RasterizerState.CLEAR_COLOR_R = red;
		RasterizerState.CLEAR_COLOR_G = green;
		RasterizerState.CLEAR_COLOR_B = blue;
		RasterizerState.CLEAR_COLOR_A = alpha;
	}

	public static void clearDepth(float depth) {
		RasterizerState.CLEAR_DEPTH = depth;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void depthFunc(int func) {
		RasterizerState.CURRENT_GRAPHICS_STATE.depthFunc = func;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void depthMask(boolean depthMask) {
		RasterizerState.setFlag(RasterizerFlags.WRITE_DEPTH, depthMask);

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void colorMask(boolean redMask, boolean greenMask, boolean blueMask, boolean alphaMask) {
		RasterizerState.setFlag(RasterizerFlags.WRITE_RED, redMask);
		RasterizerState.setFlag(RasterizerFlags.WRITE_GREEN, greenMask);
		RasterizerState.setFlag(RasterizerFlags.WRITE_BLUE, blueMask);
		RasterizerState.setFlag(RasterizerFlags.WRITE_ALPHA, alphaMask);

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void blendFuncSeparate(int srcRGB, int dstRGB, int srcAlpha, int dstAlpha) {
		GraphicsPipelineState graphicsPipelineState = RasterizerState.CURRENT_GRAPHICS_STATE;

		graphicsPipelineState.srcColor = srcRGB;
		graphicsPipelineState.dstColor = dstRGB;
		graphicsPipelineState.srcAlpha = srcAlpha;
		graphicsPipelineState.dstAlpha = dstAlpha;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void blendEquation(int func) {
		RasterizerState.CURRENT_GRAPHICS_STATE.blendEquation = func;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void logicOp(int logicOpMode) {
		RasterizerState.CURRENT_GRAPHICS_STATE.logicOp = logicOpMode;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void scissor(int x, int y, int width, int height) {
		GraphicsPipelineState graphicsPipelineState = RasterizerState.CURRENT_GRAPHICS_STATE;

		graphicsPipelineState.scissorX = x;
		graphicsPipelineState.scissorY = y;
		graphicsPipelineState.scissorWidth = width;
		graphicsPipelineState.scissorHeight = height;

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	public static void polygonOffset(float factor, float units) {
		GraphicsPipelineState graphicsPipelineState = RasterizerState.CURRENT_GRAPHICS_STATE;

		graphicsPipelineState.depthBiasConstantFactor = units;
		graphicsPipelineState.depthBiasSlopeFactor = factor;
	}

	public static void mutateState(int state, boolean enabled) {
		int flag;

		switch (state) {
			case GLConstants.GL_BLEND:
				flag = RasterizerFlags.BLEND;
				break;
			case GLConstants.GL_DEPTH_TEST:
				flag = RasterizerFlags.DEPTH_TEST;
				break;
			case GLConstants.GL_CULL_FACE:
				flag = RasterizerFlags.CULL;
				break;
			case GLConstants.GL_COLOR_LOGIC_OP:
				flag = RasterizerFlags.LOGIC_OP;
				break;
			case GLConstants.GL_SCISSOR_TEST:
				flag = RasterizerFlags.SCISSOR_TEST;
				break;
			case GLConstants.GL_POLYGON_OFFSET_FILL:
				flag = RasterizerFlags.POLYGON_OFFSET_FILL;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported state %d\n", state));
		}

		RasterizerState.setFlag(flag, enabled);

		RasterizerState.MIGHT_HAVE_CHANGED = true;
	}

	private static void setFlag(int flag, boolean state) {
		if (state) {
			RasterizerState.CURRENT_GRAPHICS_STATE.flags |= flag;
		} else {
			RasterizerState.CURRENT_GRAPHICS_STATE.flags &= ~flag;
		}
	}

	public static boolean writeDepth() {
		return (RasterizerState.CURRENT_GRAPHICS_STATE.flags & RasterizerFlags.WRITE_DEPTH) != 0;
	}

	public static int prepare() {
		// no changes at all use the last pipeline
		int lastPipelineId = RasterizerState.LAST_PIPELINE_ID;
		if (!RasterizerState.MIGHT_HAVE_CHANGED && lastPipelineId > 0) {
			RasterizerState.LAST_PIPELINE.lastUsed = Renderer.FRAME_COMPLETE_TIME;
			return lastPipelineId;
		}

		// check if its effectively equal to the previous pipeline state
		if (RasterizerState.CURRENT_GRAPHICS_STATE.equals(RasterizerState.LAST_PIPELINE)) {
			RasterizerState.LAST_PIPELINE.lastUsed = Renderer.FRAME_COMPLETE_TIME;
			return lastPipelineId;
		}

		// check map to see if there exist a pipeline meeting the current requirements
		PipelineAndId pipelineAndId = RasterizerState.PIPELINES.get(RasterizerState.CURRENT_GRAPHICS_STATE);

		if (pipelineAndId != null) {
			GraphicsPipelineState graphicsPipelineState = pipelineAndId.graphicsPipelineState;
			graphicsPipelineState.lastUsed = Renderer.FRAME_COMPLETE_TIME;
			RasterizerState.LAST_PIPELINE = pipelineAndId.graphicsPipelineState;
			RasterizerState.LAST_PIPELINE_ID = pipelineAndId.identifier;
			return pipelineAndId.identifier;
		}

		GraphicsPipelineState copy = RasterizerState.CURRENT_GRAPHICS_STATE.copy();

		pipelineAndId = new PipelineAndId(copy, RasterizerState.PIPELINE_ID++);
		copy.lastUsed = Renderer.FRAME_COMPLETE_TIME;

		RasterizerState.PIPELINES.put(pipelineAndId.graphicsPipelineState, pipelineAndId);

		RasterizerState.LAST_PIPELINE = copy;
		RasterizerState.LAST_PIPELINE_ID = pipelineAndId.identifier;

		CreateRenderPipelineStateCommand createRenderPipelineStateCommand = new CreateRenderPipelineStateCommand();

		createRenderPipelineStateCommand.pipelineIdentifier = pipelineAndId.identifier;
		createRenderPipelineStateCommand.flags = copy.flags;
		createRenderPipelineStateCommand.viewportX = copy.viewportX;
		createRenderPipelineStateCommand.viewportY = copy.viewportY;
		createRenderPipelineStateCommand.viewPortWidth = copy.viewPortWidth;
		createRenderPipelineStateCommand.viewPortHeight = copy.viewPortHeight;
		createRenderPipelineStateCommand.blendEquation = Converter.convertBlendFunc(copy.blendEquation);
		createRenderPipelineStateCommand.srcColor = Converter.convertBlendFactor(copy.srcColor);
		createRenderPipelineStateCommand.dstColor = Converter.convertBlendFactor(copy.dstColor);
		createRenderPipelineStateCommand.srcAlpha = Converter.convertBlendFactor(copy.srcAlpha);
		createRenderPipelineStateCommand.dstAlpha = Converter.convertBlendFactor(copy.dstAlpha);
		createRenderPipelineStateCommand.scissorX = copy.scissorX;
		createRenderPipelineStateCommand.scissorY = copy.scissorY;
		createRenderPipelineStateCommand.scissorWidth = copy.scissorWidth;
		createRenderPipelineStateCommand.scissorHeight = copy.scissorHeight;
		createRenderPipelineStateCommand.depthFunc = Converter.convertDepthFunc(copy.depthFunc);
		createRenderPipelineStateCommand.logicOp = Converter.convertLogicOperation(copy.logicOp);
		createRenderPipelineStateCommand.depthBiasConstantFactor = copy.depthBiasConstantFactor;
		createRenderPipelineStateCommand.depthBiasSlopeFactor = copy.depthBiasSlopeFactor;

		Renderer.addCommand(createRenderPipelineStateCommand);

		return pipelineAndId.identifier;
	}

	public static void cleanup() {
		Iterator<Map.Entry<GraphicsPipelineState, PipelineAndId>> pipelinesIt = RasterizerState.PIPELINES.entrySet().iterator();

		long currentFrame = Renderer.FRAME_COMPLETE_TIME;

		while (pipelinesIt.hasNext()) {
			Map.Entry<GraphicsPipelineState, PipelineAndId> pipelineAndIdEntry = pipelinesIt.next();
			PipelineAndId pipelineAndId = pipelineAndIdEntry.getValue();

			if (currentFrame - pipelineAndIdEntry.getKey().lastUsed > Renderer.CACHE_LIFETIME) {
				pipelinesIt.remove();

				DeleteCommand deleteCommand = new DeleteCommand();
				deleteCommand.resourceIdentifier = pipelineAndId.identifier;
				deleteCommand.resourceType = ResourceTypes.PIPELINE;

				Renderer.addCommand(deleteCommand);
			} else {
				break;
			}
		}
	}

	private static class PipelineAndId {
		final GraphicsPipelineState graphicsPipelineState;
		final int identifier;

		public PipelineAndId(GraphicsPipelineState graphicsPipelineState, int identifier) {
			this.graphicsPipelineState = graphicsPipelineState;
			this.identifier = identifier;
		}
	}
}
