package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class UpdateTextureCommand implements ICommand {
	public int identifier;
	/**
	 * {@link DataCommand}
	 */
	public int dataIdentifier;
	public int level;
	public int x;
	public int y;
	public int width;
	public int height;
	/**
	 * {@link dev.boredhuman.types.TextureFormats}
	 */
	public int format;
	public boolean isMutation;

	@Override
	public int type() {
		return CommandTypes.UPDATE_TEXTURE;
	}
}
