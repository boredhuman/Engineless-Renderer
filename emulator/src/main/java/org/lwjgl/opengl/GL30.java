package org.lwjgl.opengl;

import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.objects.FrameBufferObject;
import dev.boredhuman.renderer.state.FrameBufferState;
import dev.boredhuman.renderer.state.VertexArrayState;

public class GL30 extends GL20 {

	public static void glDeleteVertexArrays(int vertexArray) {
		VertexArrayState.deleteVertexArray(vertexArray);
	}

	public static void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level) {
		FrameBufferObject frameBufferState = FrameBufferState.getFrameBufferObject(target);

		if (level != 0) {
			throw new RuntimeException(String.format("Unsupported texture level %d\n", level));
		}

		if (textarget != GLConstants.GL_TEXTURE_2D) {
			throw new RuntimeException(String.format("Unexpected textarget %d\n", textarget));
		}

		switch (attachment) {
			case GLConstants.GL_COLOR_ATTACHMENT0:
				frameBufferState.colorAttachment0 = texture;
				break;
			case GLConstants.GL_DEPTH_ATTACHMENT:
				frameBufferState.depthAttachment = texture;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported attachment %d\n", attachment));
		}
	}

	public static void glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1, int mask, int filter) {
		FrameBufferState.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
	}

	public static void glBindFramebuffer(int target, int frameBuffer) {
		FrameBufferState.bindFrameBuffer(target, frameBuffer);
	}

	public static int glGenVertexArrays() {
		return VertexArrayState.createVertexArray();
	}

	public static int glGenRenderbuffers() {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static int glCheckFramebufferStatus(int frameBuffer) {
		return GLConstants.GL_FRAMEBUFFER_COMPLETE;
	}

	public static int glGenFramebuffers() {
		return FrameBufferState.createFrameBuffer();
	}

	public static void glBindVertexArray(int vertexArray) {
		VertexArrayState.bindVertexArray(vertexArray);
	}

	public static void glVertexAttribIPointer(int index, int size, int type, int stride, long offset) {
		VertexArrayState.vertexAttribPointer(index, size, type, false, stride, offset, true);
	}

	public static void glFramebufferRenderbuffer(int arg0, int arg1, int arg2, int arg3) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glRenderbufferStorage(int arg0, int arg1, int arg2, int arg3) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glDeleteRenderbuffers(int arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glDeleteFramebuffers(int frameBuffer) {
		FrameBufferState.deleteFrameBuffer(frameBuffer);
	}

	public static void glBindRenderbuffer(int arg0, int arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
