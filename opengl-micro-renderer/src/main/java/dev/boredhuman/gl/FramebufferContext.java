package dev.boredhuman.gl;

import org.lwjgl.opengl.GL30;

public class FramebufferContext {
	private int draw = 0;
	private int read = 0;

	public void bind(int target, int framebuffer) {
		switch (target) {
			case GL30.GL_FRAMEBUFFER:
				if (this.draw != framebuffer && this.read != framebuffer) {
					GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
				} else if (this.draw != framebuffer) {
					GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
				} else if (this.read != framebuffer) {
					GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, framebuffer);
				}
				this.draw = framebuffer;
				this.read = framebuffer;
				break;
			case GL30.GL_READ_FRAMEBUFFER:
				if (this.read != framebuffer) {
					GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, framebuffer);
				}
				this.read = framebuffer;
				break;
			case GL30.GL_DRAW_FRAMEBUFFER:
				if (this.draw != framebuffer) {
					GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
				}
				this.draw = framebuffer;
				break;
			default:
				throw new RuntimeException("Unsupported framebuffer target " + target);
		}
	}
}
