package dev.boredhuman.renderer.state;

import dev.boredhuman.types.RasterizerFlags;

public class GraphicsPipelineState {
	public int flags;
	public int viewportX;
	public int viewportY;
	public int viewPortWidth;
	public int viewPortHeight;
	public int blendEquation;
	public int srcColor;
	public int dstColor;
	public int srcAlpha;
	public int dstAlpha;
	public int scissorX;
	public int scissorY;
	public int scissorWidth;
	public int scissorHeight;
	public int depthFunc;
	public int logicOp;
	public float depthBiasConstantFactor;
	public float depthBiasSlopeFactor;
	public long lastUsed = 0;

	@Override
	public final boolean equals(Object object) {
		if (!(object instanceof GraphicsPipelineState)) {
			return false;
		}
		GraphicsPipelineState that = (GraphicsPipelineState) object;

		if (this.flags != that.flags || this.viewportX != that.viewportX || this.viewportY != that.viewportY || this.viewPortWidth != that.viewPortWidth ||
			this.viewPortHeight != that.viewPortHeight) {
			return false;
		}

		boolean blending = (this.flags & RasterizerFlags.BLEND) != 0;
		if (blending && (this.blendEquation != that.blendEquation || this.srcColor != that.srcColor || this.dstColor != that.dstColor || this.srcAlpha != that.srcAlpha ||
			this.dstAlpha != that.dstAlpha)) {
			return false;
		}

		boolean scissoring = (this.flags & RasterizerFlags.SCISSOR_TEST) != 0;
		if (scissoring && (this.scissorX != that.scissorX || this.scissorY != that.scissorY || this.scissorWidth != that.scissorWidth || this.scissorHeight != that.scissorHeight)) {
			return false;
		}

		boolean depthTesting = (this.flags & RasterizerFlags.DEPTH_TEST) != 0;
		if (depthTesting && (this.depthFunc != that.depthFunc)) {
			return false;
		}

		boolean colorLogic = (this.flags & RasterizerFlags.LOGIC_OP) != 0;
		if (colorLogic && (this.logicOp != that.logicOp)) {
			return false;
		}

		boolean polygonOffset = (this.flags & RasterizerFlags.POLYGON_OFFSET_FILL) != 0;
		if (polygonOffset && (this.depthBiasConstantFactor != that.depthBiasConstantFactor || this.depthBiasSlopeFactor != that.depthBiasSlopeFactor)) {
			return false;
		}

		return true;
	}

	@Override
	public int hashCode() {
		int result = this.flags;
		int scissorMask = (this.flags & RasterizerFlags.SCISSOR_TEST) != 0 ? 1 : 0;
		int blendMask = (this.flags & RasterizerFlags.BLEND) != 0 ? 1 : 0;
		int depthMask = (this.flags & RasterizerFlags.DEPTH_TEST) != 0 ? 1 : 0;
		int logicMask = (this.flags & RasterizerFlags.LOGIC_OP) != 0 ? 1 : 0;
		int polygonOffset = (this.flags & RasterizerFlags.POLYGON_OFFSET_FILL) != 0 ? 1 : 0;
		result = 31 * result + this.viewportX;
		result = 31 * result + this.viewportY;
		result = 31 * result + this.viewPortWidth;
		result = 31 * result + this.viewPortHeight;
		result = 31 * result + this.blendEquation * blendMask;
		result = 31 * result + this.srcColor * blendMask;
		result = 31 * result + this.dstColor * blendMask;
		result = 31 * result + this.srcAlpha * blendMask;
		result = 31 * result + this.dstAlpha * blendMask;
		result = 31 * result + this.scissorX * scissorMask;
		result = 31 * result + this.scissorY * scissorMask;
		result = 31 * result + this.scissorWidth * scissorMask;
		result = 31 * result + this.scissorHeight * scissorMask;
		result = 31 * result + this.depthFunc * depthMask;
		result = 31 * result + this.logicOp * logicMask;
		result = 31 * result + Float.hashCode(this.depthBiasConstantFactor) * polygonOffset;
		result = 31 * result + Float.hashCode(this.depthBiasSlopeFactor) * polygonOffset;
		return result;
	}

	public GraphicsPipelineState copy() {
		GraphicsPipelineState copy = new GraphicsPipelineState();

		copy.flags = this.flags;
		copy.viewportX = this.viewportX;
		copy.viewportY = this.viewportY;
		copy.viewPortWidth = this.viewPortWidth;
		copy.viewPortHeight = this.viewPortHeight;
		copy.blendEquation = this.blendEquation;
		copy.srcColor = this.srcColor;
		copy.dstColor = this.dstColor;
		copy.srcAlpha = this.srcAlpha;
		copy.dstAlpha = this.dstAlpha;
		copy.scissorX = this.scissorX;
		copy.scissorY = this.scissorY;
		copy.scissorWidth = this.scissorWidth;
		copy.scissorHeight = this.scissorHeight;
		copy.depthFunc = this.depthFunc;
		copy.logicOp = this.logicOp;
		copy.depthBiasConstantFactor = this.depthBiasConstantFactor;
		copy.depthBiasSlopeFactor = this.depthBiasSlopeFactor;

		return copy;
	}
}
