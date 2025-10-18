package dev.boredhuman;

import dev.boredhuman.commands.ICommand;
import dev.boredhuman.commands.UpdateServerCommand;
import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.server.CreateWindow;
import dev.boredhuman.types.server.ServerDataTypes;
import dev.boredhuman.types.server.UpdateCursorMode;

import java.util.ArrayList;
import java.util.List;

public class CommandProcessor {
	private final Application application;
	private final List<ICommand> renderCommands = new ArrayList<>();

	public CommandProcessor(Application application) {
		this.application = application;
	}

	public boolean process() {
		Application application = this.application;
		List<ICommand> commands = application.commandHandler.copyThenClear();
		if (commands.isEmpty()) {
			return false;
		}

		List<ICommand> renderCommands = this.renderCommands;
		renderCommands.clear();

		for (ICommand command : commands) {

			if (command.type() == CommandTypes.UPDATE_SERVER) {
				this.processUpdateServerCommand((UpdateServerCommand) command);
			} else {
				renderCommands.add(command);
			}
		}

		List<ICommand> outboundsCommands = this.application.renderer.exchange(this.renderCommands);
		this.application.commandHandler.addCommands(outboundsCommands);
		outboundsCommands.clear();

		application.commandHandler.finishedProcessingFrame();

		return true;
	}

	private void processUpdateServerCommand(UpdateServerCommand updateServerCommand) {
		Application application = this.application;

		switch (updateServerCommand.serverDataType) {
			case ServerDataTypes.CREATE_WINDOW:
				application.createWindow((CreateWindow) updateServerCommand.serverData);
				break;
			case ServerDataTypes.UPDATE_CURSOR_MODE:
				application.updateCursor((UpdateCursorMode) updateServerCommand.serverData);
				break;
			default:
				throw new RuntimeException(String.format("Unsupported server command type %d\n", updateServerCommand.serverDataType));
		}
	}
}
