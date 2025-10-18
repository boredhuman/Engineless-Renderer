package dev.boredhuman.renderer.state;

import dev.boredhuman.renderer.GLConstants;

public class PixelTransferState {
	public static int UNPACK_ROW_LENGTH = 0;
	public static int UNPACK_SKIP_ROWS = 0;
	public static int UNPACK_SKIP_PIXELS = 0;
	public static int UNPACK_ALIGNMENT = 4;

	public static int PACK_ROW_LENGTH = 0;
	public static int PACK_SKIP_ROWS = 0;
	public static int PACK_SKIP_PIXELS = 0;
	public static int PACK_ALIGNMENT = 4;

	public static void glPixelStorei(int pname, int param) {
		switch (pname) {
			case GLConstants.GL_PACK_ROW_LENGTH:
				PixelTransferState.PACK_ROW_LENGTH = param;
				break;
			case GLConstants.GL_PACK_SKIP_ROWS:
				PixelTransferState.PACK_SKIP_ROWS = param;
				break;
			case GLConstants.GL_PACK_SKIP_PIXELS:
				PixelTransferState.PACK_SKIP_PIXELS = param;
				break;
			case GLConstants.GL_PACK_ALIGNMENT:
				PixelTransferState.PACK_ALIGNMENT = param;
				break;
			case GLConstants.GL_UNPACK_ROW_LENGTH:
				PixelTransferState.UNPACK_ROW_LENGTH = param;
				break;
			case GLConstants.GL_UNPACK_SKIP_ROWS:
				PixelTransferState.UNPACK_SKIP_ROWS = param;
				break;
			case GLConstants.GL_UNPACK_SKIP_PIXELS:
				PixelTransferState.UNPACK_SKIP_PIXELS = param;
				break;
			case GLConstants.GL_UNPACK_ALIGNMENT:
				PixelTransferState.UNPACK_ALIGNMENT = param;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported pixel store state %d\n", pname));
		}
	}
}
