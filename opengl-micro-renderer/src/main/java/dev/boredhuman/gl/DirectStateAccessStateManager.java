package dev.boredhuman.gl;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL45;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class DirectStateAccessStateManager implements StateManager {

	private final StateContext stateContext = new StateContext();
	private final FramebufferContext framebufferContext = new FramebufferContext();

	@Override
	public void bindTextureToUnit(int unit, int texture) {
		if (this.stateContext.activeTextureBindings[unit] != texture) {
			GL45.glBindTextureUnit(unit, texture);
			this.stateContext.activeTextureBindings[unit] = texture;
		}
	}

	@Override
	public void bindTextureToFramebuffer(int target, int framebuffer, int attachment, int texture, int level) {
		GL45.glNamedFramebufferTexture(framebuffer, attachment, texture, level);
	}

	@Override
	public void bindFramebuffer(int target, int framebuffer) {
		this.framebufferContext.bind(target, framebuffer);
	}

	@Override
	public int createTexture2D() {
		return GL45.glCreateTextures(GL11.GL_TEXTURE_2D);
	}

	@Override
	public int createFramebuffer() {
		return GL45.glCreateFramebuffers();
	}

	@Override
	public void updateTexture(int texture, int level, int internalFormat, int x, int y, int width, int height, int format, int type, long pixels, boolean isMutation) {
		if (isMutation) {
			GL45.glTextureSubImage2D(texture, level, x, y, width, height, format, type, pixels);
			return;
		}

		this.bindTextureToUnit(0, texture);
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

			GL45.glClearNamedFramebufferfv(framebuffer, GL11.GL_COLOR, 0, colorBuffer);
		}
	}

	@Override
	public void clearDepth(int framebuffer, float depth) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			FloatBuffer depthBuffer = stack.mallocFloat(1);
			depthBuffer.put(0, depth);

			GL45.glClearNamedFramebufferfv(framebuffer, GL11.GL_DEPTH, 0, depthBuffer);
		}
	}

	@Override
	public void clearStencil(int framebuffer, int stencil) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer stencilBuffer = stack.mallocInt(1);
			stencilBuffer.put(0, stencil);

			GL45.glClearNamedFramebufferiv(framebuffer, GL11.GL_STENCIL, 0, stencilBuffer);
		}
	}

	@Override
	public void readPixels(int framebuffer, int texture, int x, int y, int width, int height, long dst) {
		if (framebuffer != 0) {
			GL45.glNamedFramebufferReadBuffer(framebuffer, GL30.GL_COLOR_ATTACHMENT0);
		} else {
			GL45.glNamedFramebufferReadBuffer(framebuffer, GL11.GL_BACK);
		}

		GL11.glReadPixels(x, y, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, dst);
	}

	public void textureParameterf(int texture, int pname, float value) {
		GL45.glTextureParameterf(texture, pname, value);
	}

	public void textureParameteri(int texture, int pname, int value) {
		GL45.glTextureParameteri(texture, pname, value);
	}

	@Override
	public void copyTexture(int srcFramebuffer, int srcX0, int srcY0, int srcX1, int srcY1, int dstFramebuffer, int dstX0, int dstY0, int dstX1, int dstY1, int filter, int mask) {
		GL45.glBlitNamedFramebuffer(srcFramebuffer, dstFramebuffer, srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
	}
}
