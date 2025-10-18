package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class DataCommand implements ICommand {
	public int identifier;
	/**
	 * Size in bytes
	 */
	public long size;
	/**
	 * 64 or 32 bit address
	 */
	public long data;

	@Override
	public int type() {
		return CommandTypes.DATA;
	}
}
