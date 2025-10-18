package dev.boredhuman;

import dev.boredhuman.renderer.GLConstants;

public class TextureUtil {
	public static int typeSize(int type) {
		switch (type) {
			case GLConstants.GL_UNSIGNED_BYTE:
				return 1;
			default:
				throw new RuntimeException(String.format("Unsupported type %d\n", type));
		}
	}

	public static int formatComponentCount(int format) {
		switch (format) {
			case GLConstants.GL_RGBA:
				return 4;
			default:
				throw new RuntimeException(String.format("Unsupported format %d\n", format));
		}
	}
}
