package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class CopyTextureCommand implements ICommand {
	public int srcTextureIdentifier;
	public int dstTextureIdentifier;
	public int srcX0;
	public int srcY0;
	public int srcX1;
	public int srcY1;
	public int dstX0;
	public int dstY0;
	public int dstX1;
	public int dstY1;
	/**
	 * {@link dev.boredhuman.types.FilterTypes} only nearest or linear is available
	 */
	public int filter;

	@Override
	public int type() {
		return CommandTypes.COPY_TEXTURE;
	}
}
