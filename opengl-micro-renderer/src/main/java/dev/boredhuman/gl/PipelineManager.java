package dev.boredhuman.gl;

import dev.boredhuman.commands.CreateRenderPipelineStateCommand;
import dev.boredhuman.types.RasterizerFlags;
import dev.boredhuman.util.RendererUtil;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class PipelineManager {
	private final Map<Integer, RenderPipeline> pipelineMap = new HashMap<>();
	private int lastPipeline = -1;

	private final RectState viewPort = new RectState(GL11::glViewport);
	private final ColorMaskState colorMaskState = new ColorMaskState();
	private final DepthMaskState depthMaskState = new DepthMaskState();
	private final BooleanState blend = new BooleanState(GL11.GL_BLEND);
	private final BlendState blendState = new BlendState();
	private final IntState blendEquation = new IntState(GL14.GL_FUNC_ADD, GL14::glBlendEquation);
	private final BooleanState scissor = new BooleanState(GL11.GL_SCISSOR_TEST);
	private final RectState scissorBounds = new RectState(GL11::glScissor);
	private final BooleanState depthTest = new BooleanState(GL11.GL_DEPTH_TEST);
	private final IntState depthFunc = new IntState(GL11.GL_LESS, GL11::glDepthFunc);
	private final BooleanState cull = new BooleanState(GL11.GL_CULL_FACE);
	private final BooleanState logicOp = new BooleanState(GL11.GL_COLOR_LOGIC_OP);
	private final IntState logicOpMode = new IntState(GL11.GL_COPY, GL11::glLogicOp);
	private final BooleanState polygonOffset = new BooleanState(GL11.GL_POLYGON_OFFSET_FILL);
	private final PolygonOffsetState polygonOffsetState = new PolygonOffsetState();

	public void apply(int pipeline) {
		// fast path
		if (this.lastPipeline == pipeline) {
			return;
		}

		RenderPipeline renderPipeline = this.pipelineMap.get(pipeline);

		this.viewPort.set(renderPipeline.viewportX, renderPipeline.viewportY, renderPipeline.viewPortWidth, renderPipeline.viewPortHeight);

		int renderFlags = renderPipeline.flags;

		boolean writeRed = (renderFlags & RasterizerFlags.WRITE_RED) != 0;
		boolean writeGreen = (renderFlags & RasterizerFlags.WRITE_GREEN) != 0;
		boolean writeBlue = (renderFlags & RasterizerFlags.WRITE_BLUE) != 0;
		boolean writeAlpha = (renderFlags & RasterizerFlags.WRITE_ALPHA) != 0;

		this.colorMaskState.set(writeRed, writeGreen, writeBlue, writeAlpha);

		boolean writeDepth = (renderFlags & RasterizerFlags.WRITE_DEPTH) != 0;

		this.depthMaskState.set(writeDepth);

		boolean blend = (renderFlags & RasterizerFlags.BLEND) != 0;
		this.blend.set(blend);
		if (blend) {
			this.blendState.set(renderPipeline.srcColor, renderPipeline.srcAlpha, renderPipeline.dstColor, renderPipeline.dstAlpha);
		}

		this.blendEquation.set(renderPipeline.blendEquation);

		boolean scissor = (renderFlags & RasterizerFlags.SCISSOR_TEST) != 0;
		this.scissor.set(scissor);
		if (scissor) {
			this.scissorBounds.set(renderPipeline.scissorX, renderPipeline.scissorY, renderPipeline.scissorWidth, renderPipeline.scissorHeight);
		}

		boolean depthTest = (renderFlags & RasterizerFlags.DEPTH_TEST) != 0;
		this.depthTest.set(depthTest);
		if (depthTest) {
			this.depthFunc.set(renderPipeline.depthFunc);
		}

		boolean logicOp = (renderFlags & RasterizerFlags.LOGIC_OP) != 0;
		this.logicOp.set(logicOp);
		if (logicOp) {
			this.logicOpMode.set(renderPipeline.logicOp);
		}

		this.cull.set((renderFlags & RasterizerFlags.CULL) != 0);

		boolean polygonOffset = (renderFlags & RasterizerFlags.POLYGON_OFFSET_FILL) != 0;
		this.polygonOffset.set(polygonOffset);
		if (polygonOffset) {
			this.polygonOffsetState.set(renderPipeline.depthBiasSlopeFactor, renderPipeline.depthBiasConstantFactor);
		}

		this.lastPipeline = pipeline;
	}

	public void add(CreateRenderPipelineStateCommand createRenderPipelineStateCommand) {
		RenderPipeline renderPipeline = new RenderPipeline();

		renderPipeline.flags = createRenderPipelineStateCommand.flags;
		renderPipeline.viewportX = createRenderPipelineStateCommand.viewportX;
		renderPipeline.viewportY = createRenderPipelineStateCommand.viewportY;
		renderPipeline.viewPortWidth = createRenderPipelineStateCommand.viewPortWidth;
		renderPipeline.viewPortHeight = createRenderPipelineStateCommand.viewPortHeight;
		renderPipeline.blendEquation = RendererUtil.getBlendEquation(createRenderPipelineStateCommand.blendEquation);
		renderPipeline.srcColor = RendererUtil.getBlendFactor(createRenderPipelineStateCommand.srcColor);
		renderPipeline.dstColor = RendererUtil.getBlendFactor(createRenderPipelineStateCommand.dstColor);
		renderPipeline.srcAlpha = RendererUtil.getBlendFactor(createRenderPipelineStateCommand.srcAlpha);
		renderPipeline.dstAlpha = RendererUtil.getBlendFactor(createRenderPipelineStateCommand.dstAlpha);
		renderPipeline.scissorX = createRenderPipelineStateCommand.scissorX;
		renderPipeline.scissorY = createRenderPipelineStateCommand.scissorY;
		renderPipeline.scissorWidth = createRenderPipelineStateCommand.scissorWidth;
		renderPipeline.scissorHeight = createRenderPipelineStateCommand.scissorHeight;
		renderPipeline.depthFunc = RendererUtil.getDepthFunc(createRenderPipelineStateCommand.depthFunc);
		renderPipeline.logicOp = RendererUtil.getLogicOp(createRenderPipelineStateCommand.logicOp);
		renderPipeline.depthBiasConstantFactor = createRenderPipelineStateCommand.depthBiasConstantFactor;
		renderPipeline.depthBiasSlopeFactor = createRenderPipelineStateCommand.depthBiasSlopeFactor;

		this.pipelineMap.put(createRenderPipelineStateCommand.pipelineIdentifier, renderPipeline);
	}

	public void delete(int pipelineId) {
		this.pipelineMap.remove(pipelineId);
	}

	public DepthMaskState getDepthMaskState() {
		return this.depthMaskState;
	}

	private static class RenderPipeline {
		int flags;
		int viewportX;
		int viewportY;
		int viewPortWidth;
		int viewPortHeight;
		int blendEquation;
		int srcColor;
		int dstColor;
		int srcAlpha;
		int dstAlpha;
		int scissorX;
		int scissorY;
		int scissorWidth;
		int scissorHeight;
		int depthFunc;
		int logicOp;
		float depthBiasConstantFactor;
		float depthBiasSlopeFactor;
	}

	private static class BooleanState {
		private final int state;
		private boolean value;

		public BooleanState(int state) {
			this.state = state;
		}

		public void set(boolean value) {
			if(this.value == value) {
				return;
			}

			if (value) {
				GL11.glEnable(this.state);
			} else {
				GL11.glDisable(this.state);
			}

			this.value = value;
		}
	}

	private static class BlendState {
		private int srcColor = GL11.GL_ONE;
		private int srcAlpha = GL11.GL_ONE;
		private int dstColor = GL11.GL_ZERO;
		private int dstAlpha = GL11.GL_ZERO;

		public void set(int srcColor, int srcAlpha, int dstColor, int dstAlpha) {
			if (this.srcColor == srcColor && this.srcAlpha == srcAlpha && this.dstColor == dstColor && this.dstAlpha == dstAlpha) {
				return;
			}

			GL14.glBlendFuncSeparate(srcColor, dstColor, srcAlpha, dstAlpha);

			this.srcColor = srcColor;
			this.srcAlpha = srcAlpha;
			this.dstColor = dstColor;
			this.dstAlpha = dstAlpha;
		}
	}

	private static class RectState {
		private int x;
		private int y;
		private int width;
		private int height;
		private final RectConsumer rectConsumer;

		public RectState(RectConsumer rectConsumer) {
			this.rectConsumer = rectConsumer;
		}

		public void set(int x, int y, int width, int height) {
			if (this.x == x && this.y == y && this.width == width && this.height == height) {
				return;
			}

			this.rectConsumer.accept(x, y, width, height);

			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
		}

		interface RectConsumer {
			void accept(int x, int y, int width, int height);
		}
	}

	private static class IntState {
		private int value;
		private final Consumer<Integer> intConsumer;

		public IntState(int initial, Consumer<Integer> intConsumer) {
			this.value = initial;
			this.intConsumer = intConsumer;
		}

		public void set(int value) {
			if (this.value == value) {
				return;
			}

			this.intConsumer.accept(value);

			this.value = value;
		}
	}

	private static class PolygonOffsetState {
		private float constant;
		private float slope;

		public void set(float slope, float constant) {
			if (this.slope == slope && this.constant == constant) {
				return;
			}

			GL11.glPolygonOffset(slope, constant);

			this.slope = slope;
			this.constant = constant;
		}
	}

	private static class ColorMaskState {
		private boolean redMask = true;
		private boolean greenMask = true;
		private boolean blueMask = true;
		private boolean alphaMask = true;

		public void set(boolean redMask, boolean greenMask, boolean blueMask, boolean alphaMask) {
			if (this.redMask == redMask && this.greenMask == greenMask && this.blueMask == blueMask && this.alphaMask == alphaMask) {
				return;
			}

			GL11.glColorMask(redMask, greenMask, blueMask, alphaMask);

			this.redMask = redMask;
			this.greenMask = greenMask;
			this.blueMask = blueMask;
			this.alphaMask = alphaMask;
		}
	}

	public static class DepthMaskState {
		private boolean backup = true;
		private boolean value = true;

		public void set(boolean value) {
			if (this.value == value) {
				return;
			}

			GL11.glDepthMask(value);

			this.value = value;
		}

		public void backup() {
			this.backup = this.value;
		}

		public void restore() {
			this.set(this.backup);
		}
	}
}