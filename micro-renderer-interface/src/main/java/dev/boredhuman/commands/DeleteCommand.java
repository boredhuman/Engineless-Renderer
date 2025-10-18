package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class DeleteCommand implements ICommand {
	public int resourceIdentifier;
	/**
	 * {@link dev.boredhuman.types.ResourceTypes }
	 */
	public int resourceType;

	@Override
	public int type() {
		return CommandTypes.DELETE_RESOURCE;
	}
}
