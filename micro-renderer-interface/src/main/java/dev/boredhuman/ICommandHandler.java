package dev.boredhuman;

import dev.boredhuman.commands.ICommand;

import java.util.List;

public interface ICommandHandler {
	CommandHandlerReference COMMAND_HANDLER_REFERENCE = new CommandHandlerReference();

	List<ICommand> exchange(List<ICommand> commandList);
}
