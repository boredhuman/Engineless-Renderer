package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.client.ClientDataTypes;

public class UpdateClientCommand implements ICommand {
	/**
	 * {@link ClientDataTypes}
	 */
	public int clientDataType;
	public Object clientData;

	@Override
	public int type() {
		return CommandTypes.UPDATE_CLIENT;
	}
}
