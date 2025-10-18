package dev.boredhuman.renderer.objects;

import dev.boredhuman.renderer.state.TextureState;

public class TextureUnit {
	private int textureId;
	private TextureObject texture;
	public int binding2D;

	public TextureObject getTextureBinding2D() {
		if (this.binding2D == this.textureId) {
			return this.texture;
		}
		this.textureId = this.binding2D;

		if (this.binding2D == 0) {
			return null;
		}

		this.texture = TextureState.TEXTURE_MAP.get(this.binding2D);

		return this.texture;
	}
}
