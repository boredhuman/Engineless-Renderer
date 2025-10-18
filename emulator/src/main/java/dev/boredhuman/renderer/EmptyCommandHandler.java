package dev.boredhuman.renderer;

import dev.boredhuman.ICommandHandler;
import dev.boredhuman.commands.DataCommand;
import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.commands.ICommand;
import dev.boredhuman.commands.UpdateClientCommand;
import dev.boredhuman.types.client.ClientDataTypes;
import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.client.MonitorState;
import dev.boredhuman.types.ResourceTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EmptyCommandHandler implements ICommandHandler {
	@Override
	public List<ICommand> exchange(List<ICommand> commandList) {
		if (commandList.isEmpty()) {
			UpdateClientCommand updateClientCommand = new UpdateClientCommand();
			updateClientCommand.clientDataType = ClientDataTypes.UPDATE_MONITOR;

			MonitorState monitorState = new MonitorState();
			monitorState.monitorWidth = 1280;
			monitorState.monitorHeight = 720;
			updateClientCommand.clientData = monitorState;

			return Collections.singletonList(updateClientCommand);
		} else {
			List<ICommand> commands = new ArrayList<>();

			for (ICommand command : commandList) {
				if (command.type() == CommandTypes.DATA) {
					DataCommand dataCommand = (DataCommand) command;

					DeleteCommand deleteCommand = new DeleteCommand();
					deleteCommand.resourceType = ResourceTypes.DATA;
					deleteCommand.resourceIdentifier = dataCommand.identifier;

					commands.add(deleteCommand);
				}
			}

			return commands;
		}
	}
}
