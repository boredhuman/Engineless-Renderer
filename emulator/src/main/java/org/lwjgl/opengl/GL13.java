package org.lwjgl.opengl;

import dev.boredhuman.renderer.state.TextureState;

public class GL13 extends GL11 {

	public static void glActiveTexture(int textureUnit) {
		TextureState.setActiveTextureUnit(textureUnit);
	}

}
