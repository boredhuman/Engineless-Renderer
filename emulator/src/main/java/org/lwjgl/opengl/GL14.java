package org.lwjgl.opengl;

import dev.boredhuman.renderer.state.RasterizerState;

public class GL14 extends GL13 {

	public static void glBlendFuncSeparate(int srcRGB, int dstRGB, int srcAlpha, int dstAlpha) {
		RasterizerState.blendFuncSeparate(srcRGB, dstRGB, srcAlpha, dstAlpha);
	}

	public static void glBlendEquation(int func) {
		RasterizerState.blendEquation(func);
	}

}
