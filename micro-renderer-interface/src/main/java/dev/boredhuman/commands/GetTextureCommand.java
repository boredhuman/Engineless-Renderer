package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class GetTextureCommand implements ICommand {
	public int textureIdentifier;
	public int x;
	public int y;
	public int width;
	public int height;
	/**
	 * Destination of the texture
	 */
	public int imageDstDataIdentifier;

	@Override
	public int type() {
		return CommandTypes.GET_TEXTURE;
	}
}
