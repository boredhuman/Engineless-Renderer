package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class UpdateBufferCommand implements ICommand {
	public int identifier;
	public int dataIdentifier;
	/**
	 * {@link dev.boredhuman.types.BufferUsage}
	 */
	public int usage;
	public long size;

	@Override
	public int type() {
		return CommandTypes.UPDATE_BUFFER;
	}
}
