package dev.boredhuman.gl;

import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.types.ResourceTypes;

import java.util.HashMap;
import java.util.Map;

public class DataManager {
	private final Map<Integer, DataCommand> clientData = new HashMap<>();
	private final GLRenderer glRenderer;

	public DataManager(GLRenderer glRenderer) {
		this.glRenderer = glRenderer;
	}

	public void addClientData(DataCommand dataCommand) {
		this.clientData.put(dataCommand.identifier, dataCommand);
	}

	public DataCommand getClientData(int dataIdentifier) {
		return this.clientData.get(dataIdentifier);
	}

	public void freeClientData(int dataIdentifier) {
		if (dataIdentifier == 0) {
			return;
		}

		this.clientData.remove(dataIdentifier);

		DeleteCommand deleteCommand = new DeleteCommand();
		deleteCommand.resourceIdentifier = dataIdentifier;
		deleteCommand.resourceType = ResourceTypes.DATA;

		this.glRenderer.addCommand(deleteCommand);
	}
}
