package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class UpdateServerCommand implements ICommand {
	/**
	 * {@link dev.boredhuman.types.server.ServerDataTypes}
	 */
	public int serverDataType;
	public Object serverData;

	@Override
	public int type() {
		return CommandTypes.UPDATE_SERVER;
	}
}
