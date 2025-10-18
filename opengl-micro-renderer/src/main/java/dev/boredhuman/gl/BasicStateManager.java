package dev.boredhuman.gl;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class BasicStateManager implements StateManager {
	private final StateContext stateContext = new StateContext();
	private final FramebufferContext framebufferContext = new FramebufferContext();

	@Override
	public void bindTextureToUnit(int unit, int texture) {
		if (this.stateContext.activeTextureUnit != unit) {
			GL13.glActiveTexture(GL13.GL_TEXTURE0 + unit);
			this.stateContext.activeTextureUnit = unit;
		}

		if (this.stateContext.activeTextureBindings[unit] != texture) {
			this.stateContext.activeTextureBindings[unit] = texture;
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		}
	}

	@Override
	public void bindTextureToFramebuffer(int target, int framebuffer, int attachment, int texture, int level) {
		this.bindTextureToUnit(0, texture);
		this.framebufferContext.bind(target, framebuffer);
		GL30.glFramebufferTexture2D(target, attachment, GL11.GL_TEXTURE_2D, texture, level);
	}

	@Override
	public void bindFramebuffer(int target, int framebuffer) {
		this.framebufferContext.bind(target, framebuffer);
	}

	@Override
	public int createTexture2D() {
		int texture = GL11.glGenTextures();
		this.bindTextureToUnit(0, texture);
		return texture;
	}

	@Override
	public int createFramebuffer() {
		return GL30.glGenFramebuffers();
	}

	@Override
	public void updateTexture(int texture, int level, int internalFormat, int x, int y, int width, int height, int format, int type, long pixels, boolean isMutation) {
		this.bindTextureToUnit(0, texture);

		if (isMutation) {
			GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, level, x, y, width, height, format, type, pixels);
			return;
		}

		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, internalFormat, width, height, 0, format, type, pixels);
	}

	@Override
	public void clearColor(int framebuffer, float red, float green, float blue, float alpha) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			FloatBuffer colorBuffer = stack.mallocFloat(4);
			colorBuffer.put(0, red);
			colorBuffer.put(1, green);
			colorBuffer.put(2, blue);
			colorBuffer.put(3, alpha);

			this.framebufferContext.bind(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
			GL30.glClearBufferfv(GL11.GL_COLOR, 0, colorBuffer);
		}
	}

	@Override
	public void clearDepth(int framebuffer, float depth) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			FloatBuffer depthBuffer = stack.mallocFloat(1);
			depthBuffer.put(0, depth);

			this.framebufferContext.bind(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
			GL30.glClearBufferfv(GL11.GL_DEPTH, 0, depthBuffer);
		}
	}

	@Override
	public void clearStencil(int framebuffer, int stencil) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer stencilBuffer = stack.mallocInt(1);
			stencilBuffer.put(0, stencil);

			this.framebufferContext.bind(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
			GL30.glClearBufferuiv(GL11.GL_STENCIL, 0, stencilBuffer);
		}
	}

	@Override
	public void readPixels(int framebuffer, int texture, int x, int y, int width, int height, long dst) {
		this.framebufferContext.bind(GL30.GL_READ_FRAMEBUFFER, framebuffer);
		GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, texture, 0);

		GL11.glReadPixels(x, y, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, dst);

		GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, 0, 0, 0);
	}

	@Override
	public void textureParameterf(int texture, int pname, float value) {
		this.bindTextureToUnit(0, texture);
		GL11.glTexParameterf(GL11.GL_TEXTURE_2D, pname, value);
	}

	@Override
	public void textureParameteri(int texture, int pname, int value) {
		this.bindTextureToUnit(0, texture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, pname, value);
	}

	@Override
	public void copyTexture(int srcFramebuffer, int srcX0, int srcY0, int srcX1, int srcY1, int dstFramebuffer, int dstX0, int dstY0, int dstX1, int dstY1, int filter, int mask) {
		this.bindFramebuffer(GL30.GL_READ_FRAMEBUFFER, srcFramebuffer);
		this.bindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, dstFramebuffer);

		GL30.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
	}
}
