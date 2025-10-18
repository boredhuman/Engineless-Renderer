package dev.boredhuman.renderer.objects;

import dev.boredhuman.renderer.Limits;
import dev.boredhuman.renderer.state.SamplerObject;

public class TextureObject {
	public final SamplerObject samplerObject = new SamplerObject();
	public int internalFormat;

	public final TextureImage[] images = new TextureImage[Limits.TEXTURE_LEVELS];
}
