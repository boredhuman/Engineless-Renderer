package dev.boredhuman.renderer.state;

import dev.boredhuman.commands.ClearTextureCommand;
import dev.boredhuman.commands.CopyTextureCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.FrameBufferObject;
import dev.boredhuman.types.TextureTypes;

import java.util.HashMap;
import java.util.Map;

public class FrameBufferState {
	public static int FRAME_BUFFER_IDS = 1;
	public static final Map<Integer, FrameBufferObject> FRAME_BUFFER_MAP = new HashMap<>();
	public static int DRAW_FRAMEBUFFER_BINDING;
	public static int READ_FRAMEBUFFER_BINDING;

	public static int createFrameBuffer() {
		int id = FrameBufferState.FRAME_BUFFER_IDS++;

		FrameBufferState.FRAME_BUFFER_MAP.put(id, new FrameBufferObject());

		return id;
	}

	public static void deleteFrameBuffer(int frameBuffer) {
		FrameBufferState.FRAME_BUFFER_MAP.remove(frameBuffer);
	}

	public static FrameBufferObject getFrameBufferObject(int target) {
		int id = target == GLConstants.GL_READ_FRAMEBUFFER ? FrameBufferState.READ_FRAMEBUFFER_BINDING : FrameBufferState.DRAW_FRAMEBUFFER_BINDING;

		return FrameBufferState.FRAME_BUFFER_MAP.get(id);
	}

	public static void bindFrameBuffer(int target, int framebuffer) {
		switch (target) {
			case GLConstants.GL_FRAMEBUFFER:
				FrameBufferState.DRAW_FRAMEBUFFER_BINDING = framebuffer;
				FrameBufferState.READ_FRAMEBUFFER_BINDING = framebuffer;
				break;
			case GLConstants.GL_READ_FRAMEBUFFER:
				FrameBufferState.READ_FRAMEBUFFER_BINDING = framebuffer;
				break;
			case GLConstants.GL_DRAW_FRAMEBUFFER:
				FrameBufferState.DRAW_FRAMEBUFFER_BINDING = framebuffer;
				break;
			default:
				throw new RuntimeException("Unsupported framebuffer target " + target);
		}
	}

	public static void clear(int flags) {
		boolean colorAttachment = (flags & GLConstants.GL_COLOR_BUFFER_BIT) != 0;
		boolean depthAttachment = (flags & GLConstants.GL_DEPTH_BUFFER_BIT) != 0;
		boolean stencilAttachment = (flags & GLConstants.GL_STENCIL_BUFFER_BIT) != 0;

		if (colorAttachment) {
			FrameBufferState.clearTexture(FrameBufferState.getColorAttachmentTexture(), TextureTypes.COLOR);
		}

		if (depthAttachment && RasterizerState.writeDepth()) {
			FrameBufferState.clearTexture(FrameBufferState.getDepthAttachmentTexture(), TextureTypes.DEPTH);
		}

		if (stencilAttachment) {
			FrameBufferState.clearTexture(0, TextureTypes.STENCIL);
		}
	}

	public static int getColorAttachmentTexture() {
		if (FrameBufferState.DRAW_FRAMEBUFFER_BINDING == 0) {
			return 0;
		} else {
			return FrameBufferState.getFrameBufferObject(FrameBufferState.DRAW_FRAMEBUFFER_BINDING).colorAttachment0;
		}
	}

	public static int getDepthAttachmentTexture() {
		if (FrameBufferState.DRAW_FRAMEBUFFER_BINDING == 0) {
			return 0;
		} else {
			return FrameBufferState.getFrameBufferObject(FrameBufferState.DRAW_FRAMEBUFFER_BINDING).depthAttachment;
		}
	}

	private static void clearTexture(int texture, int textureType) {
		ClearTextureCommand clearTextureCommand = new ClearTextureCommand();
		clearTextureCommand.textureIdentifier = texture;
		clearTextureCommand.textureType = textureType;

		clearTextureCommand.red = RasterizerState.CLEAR_COLOR_R;
		clearTextureCommand.green = RasterizerState.CLEAR_COLOR_G;
		clearTextureCommand.blue = RasterizerState.CLEAR_COLOR_B;
		clearTextureCommand.alpha = RasterizerState.CLEAR_COLOR_A;
		clearTextureCommand.depth = RasterizerState.CLEAR_DEPTH;
		clearTextureCommand.stencil = 0;

		Renderer.addCommand(clearTextureCommand);
	}

	public static void glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1, int mask, int filter) {
		if (filter != GLConstants.GL_NEAREST && filter != GLConstants.GL_LINEAR) {
			throw new RuntimeException(String.format("Unsupported filter type %d", filter));
		}

		if ((mask & ~(GLConstants.GL_COLOR_BUFFER_BIT | GLConstants.GL_DEPTH_BUFFER_BIT)) != 0) {
			throw new RuntimeException(String.format("Unsupported masks %d", mask));
		}

		if ((mask & GLConstants.GL_COLOR_BUFFER_BIT) != 0) {
			int src = FrameBufferState.getFrameBufferObject(GLConstants.GL_READ_FRAMEBUFFER).colorAttachment0;
			int dst = FrameBufferState.getFrameBufferObject(GLConstants.GL_DRAW_FRAMEBUFFER).colorAttachment0;

			CopyTextureCommand copyTextureCommand = new CopyTextureCommand();

			copyTextureCommand.srcX0 = Math.min(srcX0, srcX1);
			copyTextureCommand.srcY0 = Math.min(srcY0, srcY1);
			copyTextureCommand.srcX1 = Math.max(srcX0, srcX1);
			copyTextureCommand.srcY1 = Math.max(srcY0, srcY1);

			copyTextureCommand.dstX0 = Math.min(dstX0, dstX1);
			copyTextureCommand.dstY0 = Math.min(dstY0, dstY1);
			copyTextureCommand.dstX1 = Math.max(dstX0, dstX1);
			copyTextureCommand.dstY1 = Math.max(dstY0, dstY1);

			copyTextureCommand.srcTextureIdentifier = src;
			copyTextureCommand.dstTextureIdentifier = dst;

			copyTextureCommand.filter = Converter.convertFilterType(filter);

			Renderer.addCommand(copyTextureCommand);
		}

		if ((mask & GLConstants.GL_DEPTH_BUFFER_BIT) != 0) {
			int src = FrameBufferState.getFrameBufferObject(GLConstants.GL_READ_FRAMEBUFFER).depthAttachment;
			int dst = FrameBufferState.getFrameBufferObject(GLConstants.GL_DRAW_FRAMEBUFFER).depthAttachment;

			CopyTextureCommand copyTextureCommand = new CopyTextureCommand();

			copyTextureCommand.srcX0 = Math.min(srcX0, srcX1);
			copyTextureCommand.srcY0 = Math.min(srcY0, srcY1);
			copyTextureCommand.srcX1 = Math.max(srcX0, srcX1);
			copyTextureCommand.srcY1 = Math.max(srcY0, srcY1);

			copyTextureCommand.dstX0 = Math.min(dstX0, dstX1);
			copyTextureCommand.dstY0 = Math.min(dstY0, dstY1);
			copyTextureCommand.dstX1 = Math.max(dstX0, dstX1);
			copyTextureCommand.dstY1 = Math.max(dstY0, dstY1);

			copyTextureCommand.srcTextureIdentifier = src;
			copyTextureCommand.dstTextureIdentifier = dst;

			copyTextureCommand.filter = Converter.convertFilterType(filter);

			Renderer.addCommand(copyTextureCommand);
		}
	}
}
