package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class ClearTextureCommand implements ICommand {
	public int textureIdentifier;
	/**
	 * {@link dev.boredhuman.types.TextureTypes}
	 */
	public int textureType;
	public float red;
	public float green;
	public float blue;
	public float alpha;
	public float depth;
	public int stencil;

	@Override
	public int type() {
		return CommandTypes.CLEAR_TEXTURE;
	}
}
