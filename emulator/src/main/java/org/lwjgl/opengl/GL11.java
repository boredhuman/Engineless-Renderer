package org.lwjgl.opengl;

import dev.boredhuman.Util;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.Limits;
import dev.boredhuman.renderer.objects.TextureImage;
import dev.boredhuman.renderer.objects.TextureObject;
import dev.boredhuman.renderer.state.FrameBufferState;
import dev.boredhuman.renderer.state.PixelTransferState;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.state.RasterizerState;
import dev.boredhuman.renderer.state.SamplerObject;
import dev.boredhuman.renderer.state.TextureState;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;
import java.nio.ByteBuffer;

public class GL11 {

	public static void glDrawElements(int topology, int first, int type, long eboOffset) {
		Renderer.drawElement(topology, first, type, eboOffset);
	}

	public static void glPixelStorei(int pname, int param) {
		PixelTransferState.glPixelStorei(pname, param);
	}

	public static void glDisable(int state) {
		RasterizerState.mutateState(state, false);
	}

	public static void glStencilFunc(int arg0, int arg1, int arg2) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glLogicOp(int arg0) {
		RasterizerState.logicOp(arg0);
	}

	public static void glPolygonMode(int arg0, int arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static String glGetString(int arg0) {
		switch (arg0) {
			case GLConstants.GL_VENDOR:
				return "Unknown Vendor";
			case GLConstants.GL_RENDERER:
				return "Custom";
			case GLConstants.GL_VERSION:
				return "3.2";
			case GLConstants.GL_EXTENSIONS:
				return "";
			default:
				throw new RuntimeException(String.format("%d unsupported gl constant", arg0));
		}
	}

	public static void glClearDepth(double depth) {
		RasterizerState.clearDepth((float) depth);
	}

	public static void glClear(int flags) {
		FrameBufferState.clear(flags);
	}

	public static void glCopyTexSubImage2D(int arg0, int arg1, int arg2, int arg3, int arg4, int arg5, int arg6, int arg7) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glEnable(int state) {
		RasterizerState.mutateState(state, true);
	}

	public static void glTexSubImage2D(int target, int level, int xOffset, int yOffset, int width, int height, int format, int type, long pixels) {
		TextureState.upload(target, level, -1, xOffset, yOffset, width, height, format, type, pixels, true);
	}

	public static void glViewport(int x, int y, int width, int height) {
		RasterizerState.viewport(x, y, width, height);
	}

	public static int glGetInteger(int pname) {
		switch (pname) {
			case GLConstants.GL_MAX_TEXTURE_SIZE:
				return Limits.GL_MAX_TEXTURE_SIZE;
			default:
				throw new RuntimeException(String.format("Unsupported query parameter %d\n", pname));
		}
	}

	public static void glDeleteTextures(int texture) {
		TextureState.deleteTexture(texture);
	}

	public static int glGetTexLevelParameteri(int target, int level, int pname) {
		TextureObject textureObject = TextureState.getTexture(target);

		TextureImage textureImage = textureObject.images[level];
		switch (pname) {
			case GLConstants.GL_TEXTURE_WIDTH:
				return textureImage.width;
			case GLConstants.GL_TEXTURE_HEIGHT:
				return textureImage.height;
			default:
				throw new RuntimeException(String.format("Unsupported query parameter %d\n", pname));
		}
	}

	public static void glTexParameteri(int target, int pname, int value) {
		SamplerObject samplerObject = TextureState.getTexture(target).samplerObject;

		switch (pname) {
			case GLConstants.GL_TEXTURE_MIN_FILTER:
				samplerObject.setMinFilter(value);
				break;
			case GLConstants.GL_TEXTURE_MAG_FILTER:
				samplerObject.setMagFilter(value);
				break;
			case GLConstants.GL_TEXTURE_WRAP_S:
				samplerObject.setWrapS(value);
				break;
			case GLConstants.GL_TEXTURE_WRAP_T:
				samplerObject.setWrapT(value);
				break;
			case GLConstants.GL_TEXTURE_MIN_LOD:
				samplerObject.setMinLOD(value);
				break;
			case GLConstants.GL_TEXTURE_MAX_LOD:
				samplerObject.setMaxLOD(value);
				break;
			case GLConstants.GL_TEXTURE_COMPARE_MODE:
				if (value != 0) {
					throw new RuntimeException("Lacking support for texture compare mode");
				}
				break;
			case GLConstants.GL_TEXTURE_MAX_LEVEL:
				samplerObject.setMaxLevel(value);
				break;
			default:
				throw new RuntimeException(String.format("glTexParameteri: Unsupported tex parameter %d\n", pname));
		}
	}

	public static void glScissor(int x, int y, int width, int height) {
		RasterizerState.scissor(x, y, width, height);
	}

	public static void glReadPixels(int x, int y, int width, int height, int format, int type, long pixels) {
		if (format != GLConstants.GL_RGBA || type != GLConstants.GL_UNSIGNED_BYTE) {
			throw new RuntimeException(String.format("read pixels unsupported format %d or type %d\n", format, type));
		}

		int colorAttachmentTexture = FrameBufferState.getColorAttachmentTexture();
		Renderer.getTexture(colorAttachmentTexture, x, y, width, height, pixels);
	}

	public static void glReadPixels(int x, int y, int width, int height, int format, int type, ByteBuffer pixelsBuffer) {
		GL11.glReadPixels(x, y, width, height, format, type, MemoryUtil.memAddress(pixelsBuffer));
	}

	public static void glTexImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, IntBuffer pixels) {
		TextureState.upload(target, level, internalFormat, 0, 0, width, height, format, type, MemoryUtil.memAddress(pixels), false);
	}

	public static void glColorMask(boolean redMask, boolean greenMask, boolean blueMask, boolean alphaMask) {
		RasterizerState.colorMask(redMask, greenMask, blueMask, alphaMask);
	}

	public static void glDeleteTextures(int[] textures) {
		if (textures == null) {
			return;
		}

		for (int texture : textures) {
			TextureState.deleteTexture(texture);
		}
	}

	public static void glDrawPixels(int width, int height, int format, int type, long pixels) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glBindTexture(int target, int texture) {
		switch (target) {
			case GLConstants.GL_TEXTURE_2D:
				TextureState.bindTexture2d(texture);
				break;
			default:
				throw new RuntimeException(String.format("Unsupported texture target 0x%x\n", target));
		}
	}

	public static int glGenTextures() {
		return TextureState.createTexture();
	}

	public static void glGetTexImage(int target, int level, int format, int type, long pixels) {
		if (format != GLConstants.GL_RGBA || type != GLConstants.GL_UNSIGNED_BYTE) {
			throw new RuntimeException(String.format("getTexImage unsupported format %d or type %d\n", format, type));
		}

		if (level != 0) {
			throw new RuntimeException(String.format("getTexImage unsupported level %d\n", level));
		}

		if (target != GLConstants.GL_TEXTURE_2D) {
			throw new RuntimeException(String.format("getTexImage unsupported texture target %d\n", target));
		}

		int bound = TextureState.getBoundTextureId();
		TextureObject texture = TextureState.getTexture(target);
		TextureImage textureImage = texture.images[0];

		Renderer.getTexture(bound, 0, 0, textureImage.width, textureImage.height, pixels);
	}

	public static void glGenTextures(int[] textures) {
		if (textures == null) {
			return;
		}

		for (int i = 0, len = textures.length; i < len; i++) {
			textures[i] = GL11.glGenTextures();
		}
	}

	public static void glTexParameterf(int target, int pname, float param) {
		SamplerObject samplerObject = TextureState.getTexture(target).samplerObject;

		switch (pname) {
			case GLConstants.GL_TEXTURE_LOD_BIAS:
				samplerObject.setLODBias(Util.clamp(-Limits.GL_MAX_TEXTURE_LOD_BIAS, Limits.GL_MAX_TEXTURE_LOD_BIAS, param));
				break;
			case GLConstants.GL_TEXTURE_MIN_LOD:
				samplerObject.setMinLOD(param);
				break;
			case GLConstants.GL_TEXTURE_MAX_LOD:
				samplerObject.setMaxLOD(param);
				break;
			default:
				throw new RuntimeException(String.format("Unsupported texture parameter %d\n", pname));
		}
	}

	public static void glClearColor(float red, float green, float blue, float alpha) {
		RasterizerState.clearColor(red, green, blue, alpha);
	}

	public static void glBlendFunc(int src, int dst) {
		GL14.glBlendFuncSeparate(src, dst, src, dst);
	}

	public static int glGetError() {
		return GLConstants.GL_NO_ERROR;
	}

	public static void glDepthMask(boolean depthMask) {
		RasterizerState.depthMask(depthMask);
	}

	public static void glStencilOp(int arg0, int arg1, int arg2) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glPolygonOffset(float factor, float units) {
		RasterizerState.polygonOffset(factor, units);
	}

	public static void glDepthFunc(int func) {
		RasterizerState.depthFunc(func);
	}

	public static void glClearStencil(int arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static void glStencilMask(int arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
