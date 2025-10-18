package dev.boredhuman.gl;

import org.lwjgl.opengl.GL30;

import java.util.HashMap;
import java.util.Map;

public class FramebufferManager {
	private final Map<FramebufferTextures, Integer> frameBuffers = new HashMap<>();
	private final GLRenderer glRenderer;

	public FramebufferManager(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	public void bind(int color, int depth) {
		if (color == 0) {
			this.glRenderer.stateManager.bindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, 0);
			return;
		}

		FramebufferTextures framebufferTextures = new FramebufferTextures(color, depth);

		Integer fbo = this.frameBuffers.get(framebufferTextures);

		if (fbo == null) {
			fbo = this.glRenderer.stateManager.createFramebuffer();

			int colorHandle = this.glRenderer.textureManager.getTextureHandle(color);
			int depthHandle = this.glRenderer.textureManager.getTextureHandle(depth);

			this.glRenderer.stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo, GL30.GL_COLOR_ATTACHMENT0, colorHandle, 0);
			this.glRenderer.stateManager.bindTextureToFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo, GL30.GL_DEPTH_ATTACHMENT, depthHandle, 0);

			this.frameBuffers.put(framebufferTextures, fbo);
		} else {
			this.glRenderer.stateManager.bindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
		}
	}

	public static class FramebufferTextures {
		public final int colorTexture;
		public final int depthStencilTexture;

		public FramebufferTextures(int colorTexture, int depthStencilTexture) {
			this.colorTexture = colorTexture;
			this.depthStencilTexture = depthStencilTexture;
		}

		@Override
		public final boolean equals(Object object) {
			if (!(object instanceof FramebufferTextures)) {
				return false;
			}

			FramebufferTextures that = (FramebufferTextures) object;
			return this.colorTexture == that.colorTexture && this.depthStencilTexture == that.depthStencilTexture;
		}

		@Override
		public int hashCode() {
			int result = this.colorTexture;
			result = 31 * result + this.depthStencilTexture;
			return result;
		}
	}
}
