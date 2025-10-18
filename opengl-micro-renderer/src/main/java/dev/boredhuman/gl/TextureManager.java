package dev.boredhuman.gl;

import dev.boredhuman.commands.ClearTextureCommand;
import dev.boredhuman.commands.CopyTextureCommand;
import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.commands.GetTextureCommand;
import dev.boredhuman.commands.UpdateTextureCommand;
import dev.boredhuman.types.FilterTypes;
import dev.boredhuman.types.TextureFormats;
import dev.boredhuman.types.TextureTypes;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import java.util.HashMap;
import java.util.Map;

public class TextureManager {

	private final GLRenderer glRenderer;
	private int primarySwapFramebuffer = -1;
	private int secondarySwapFramebuffer = -1;

	public TextureManager(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	private final Map<Integer, TextureInfo> textureObjects = new HashMap<>();

	public void updateTexture(UpdateTextureCommand updateTextureCommand) {
		TextureInfo textureInfo = this.textureObjects.get(updateTextureCommand.identifier);

		if (textureInfo == null) {
			textureInfo = new TextureInfo();
			textureInfo.isColorFormat = TextureManager.isColorFormat(updateTextureCommand.format);
			textureInfo.texture = this.glRenderer.stateManager.createTexture2D();
			this.textureObjects.put(updateTextureCommand.identifier, textureInfo);
		}

		int format = TextureManager.getFormat(updateTextureCommand.format);
		int type = TextureManager.getType(updateTextureCommand.format);

		long pixelsAddress = 0L;
		if (updateTextureCommand.dataIdentifier != 0) {
			DataCommand dataCommand = this.glRenderer.dataManager.getClientData(updateTextureCommand.dataIdentifier);
			pixelsAddress = dataCommand.data;
		}

		int internalFormat = TextureManager.internalFormat(updateTextureCommand.format);

		this.glRenderer.stateManager.updateTexture(textureInfo.texture, updateTextureCommand.level, internalFormat, updateTextureCommand.x, updateTextureCommand.y,
			updateTextureCommand.width, updateTextureCommand.height, format, type, pixelsAddress, updateTextureCommand.isMutation);

		this.glRenderer.dataManager.freeClientData(updateTextureCommand.dataIdentifier);
	}

	public void deleteTexture(int textureIdentifier) {
		TextureInfo textureInfo = this.textureObjects.remove(textureIdentifier);

		if (textureInfo == null) {
			System.out.printf("tried to delete invalid texture %d\n", textureIdentifier);
		}

		GL11.glDeleteTextures(textureIdentifier);
	}

	public void clear(ClearTextureCommand clearTextureCommand) {
		StateManager stateManager = this.glRenderer.stateManager;
		PipelineManager pipelineManager = this.glRenderer.pipelineManager;

		int textureIdentifier = clearTextureCommand.textureIdentifier;
		int textureType = clearTextureCommand.textureType;

		if (textureIdentifier == 0) {
			switch (textureType) {
				case TextureTypes.COLOR:
					stateManager.clearColor(0, clearTextureCommand.red, clearTextureCommand.green, clearTextureCommand.blue, clearTextureCommand.alpha);
					break;
				case TextureTypes.DEPTH:
					pipelineManager.getDepthMaskState().backup();
					pipelineManager.getDepthMaskState().set(true);
					stateManager.clearDepth(0, clearTextureCommand.depth);
					pipelineManager.getDepthMaskState().restore();
					break;
				case TextureTypes.STENCIL:
					stateManager.clearStencil(0, clearTextureCommand.stencil);
					break;
				default:
					throw new RuntimeException(String.format("Unsupported clear texture type %d\n", textureType));
			}

			return;
		}

		TextureInfo textureInfo = this.textureObjects.get(textureIdentifier);
		this.bindTexture(0, textureInfo.texture);
		int swapFramebuffer = this.getPrimarySwapFramebuffer();

		switch (textureType) {
			case TextureTypes.COLOR:
				stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, swapFramebuffer, GL30.GL_COLOR_ATTACHMENT0, textureInfo.texture, 0);
				stateManager.clearColor(swapFramebuffer, clearTextureCommand.red, clearTextureCommand.green, clearTextureCommand.blue, clearTextureCommand.alpha);
				stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, swapFramebuffer, GL30.GL_COLOR_ATTACHMENT0, 0, 0);
				break;
			case TextureTypes.DEPTH:
				stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, swapFramebuffer, GL30.GL_DEPTH_ATTACHMENT, textureInfo.texture, 0);
				pipelineManager.getDepthMaskState().backup();
				pipelineManager.getDepthMaskState().set(true);
				stateManager.clearDepth(swapFramebuffer, clearTextureCommand.depth);
				pipelineManager.getDepthMaskState().restore();
				stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, swapFramebuffer, GL30.GL_DEPTH_ATTACHMENT, 0, 0);
				break;
			case TextureTypes.STENCIL:
				stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, swapFramebuffer, GL30.GL_STENCIL_ATTACHMENT, textureInfo.texture, 0);
				stateManager.clearStencil(swapFramebuffer, clearTextureCommand.stencil);
				stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, swapFramebuffer, GL30.GL_STENCIL_ATTACHMENT, 0, 0);
				break;
			default:
				throw new RuntimeException(String.format("Unsupported clear texture type %d\n", textureType));
		}
	}

	public int getPrimarySwapFramebuffer() {
		if (this.primarySwapFramebuffer == -1) {
			this.primarySwapFramebuffer = this.glRenderer.stateManager.createFramebuffer();
		}

		return this.primarySwapFramebuffer;
	}

	public int getSecondarySwapFramebuffer() {
		if (this.secondarySwapFramebuffer == -1) {
			this.secondarySwapFramebuffer = this.glRenderer.stateManager.createFramebuffer();
		}

		return this.secondarySwapFramebuffer;
	}

	public void bindWithSampler(int textureUnit, int texture, int sampler) {
		if (texture == 0) {
			this.bindTexture(textureUnit, 0);
			return;
		}

		TextureInfo textureInfo = this.textureObjects.get(texture);

		this.bindTexture(textureUnit, textureInfo.texture);

		if (textureInfo.currentSampler != -1 && textureInfo.currentSampler == sampler) {
			return;
		}

		textureInfo.currentSampler = sampler;
		this.glRenderer.samplerManager.setup(textureInfo.texture, sampler);
	}

	public void processGetTextureCommand(GetTextureCommand getTextureCommand) {
		DataCommand dataCommand = this.glRenderer.dataManager.getClientData(getTextureCommand.imageDstDataIdentifier);

		TextureInfo textureInfo = this.textureObjects.get(getTextureCommand.textureIdentifier);

		this.glRenderer.stateManager.readPixels(
			this.primarySwapFramebuffer, textureInfo.texture, getTextureCommand.x, getTextureCommand.y, getTextureCommand.width, getTextureCommand.height, dataCommand.data
		);
	}

	public void processCopyTextureCommand(CopyTextureCommand cmd) {
		int primarySwapFramebuffer = this.getPrimarySwapFramebuffer();
		int secondarySwapFramebuffer = this.getSecondarySwapFramebuffer();

		TextureInfo srcTextureInfo = this.textureObjects.get(cmd.srcTextureIdentifier);
		TextureInfo dstTextureInfo = this.textureObjects.get(cmd.dstTextureIdentifier);

		if (srcTextureInfo.isColorFormat != dstTextureInfo.isColorFormat) {
			throw new RuntimeException("Both textures must have the same texture type when blitting");
		}

		int attachment;
		int mask;
		if (srcTextureInfo.isColorFormat) {
			attachment = GL30.GL_COLOR_ATTACHMENT0;
			mask = GL11.GL_COLOR_BUFFER_BIT;
		} else {
			attachment = GL30.GL_DEPTH_ATTACHMENT;
			mask = GL11.GL_DEPTH_BUFFER_BIT;
		}

		int srcTexture = srcTextureInfo.texture;
		int dstTexture = dstTextureInfo.texture;

		this.glRenderer.stateManager.bindTextureToFramebuffer(GL30.GL_READ_FRAMEBUFFER, primarySwapFramebuffer, attachment, srcTexture, 0);
		this.glRenderer.stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, secondarySwapFramebuffer, attachment, dstTexture, 0);

		int filter;
		switch (cmd.filter) {
			case FilterTypes.NEAREST:
				filter = GL11.GL_NEAREST;
				break;
			case FilterTypes.LINEAR:
				filter = GL11.GL_LINEAR;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported filter type %d", cmd.filter));
		}

		this.glRenderer.stateManager.copyTexture(
			primarySwapFramebuffer, cmd.srcX0, cmd.srcY0, cmd.srcX1, cmd.srcY1, secondarySwapFramebuffer,
			cmd.dstX0, cmd.dstY0, cmd.dstX1, cmd.dstY1, filter, mask
		);

		this.glRenderer.stateManager.bindTextureToFramebuffer(GL30.GL_READ_FRAMEBUFFER, primarySwapFramebuffer, attachment, 0, 0);
		this.glRenderer.stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, secondarySwapFramebuffer, attachment, 0, 0);
	}

	public int getTextureHandle(int textureIdentifier) {
		return this.textureObjects.get(textureIdentifier).texture;
	}

	public void bindTexture(int unit, int texture) {
		this.glRenderer.stateManager.bindTextureToUnit(unit, texture);
	}

	public static int getFormat(int format) {
		switch (format) {
			case TextureFormats.RGBA8_UNORM:
				return GL11.GL_RGBA;
			case TextureFormats.DEPTH_FLOAT:
				return GL11.GL_DEPTH_COMPONENT;
			default:
				throw new RuntimeException(String.format("Unsupported format %d\n", format));
		}
	}

	public static int getType(int format) {
		switch (format) {
			case TextureFormats.RGBA8_UNORM:
				return GL11.GL_UNSIGNED_BYTE;
			case TextureFormats.DEPTH_FLOAT:
				return GL11.GL_FLOAT;
			default:
				throw new RuntimeException(String.format("Unsupported format %d\n", format));
		}
	}

	public static int internalFormat(int format) {
		switch (format) {
			case TextureFormats.RGBA8_UNORM:
				return GL11.GL_RGBA8;
			case TextureFormats.DEPTH_FLOAT:
				return GL14.GL_DEPTH_COMPONENT32;
			default:
				throw new RuntimeException(String.format("Unsupported format %d\n", format));
		}
	}

	public static boolean isColorFormat(int format) {
		switch (format) {
			case TextureFormats.RGBA8_UNORM:
				return true;
			case TextureFormats.DEPTH_FLOAT:
				return false;
			default:
				throw new RuntimeException(String.format("Unsupported format %d\n", format));
		}
	}

	public static class TextureInfo {
		public int texture;
		public boolean isColorFormat;
		public int currentSampler = -1;
	}
}
