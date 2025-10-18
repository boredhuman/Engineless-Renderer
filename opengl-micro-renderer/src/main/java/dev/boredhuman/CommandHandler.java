package dev.boredhuman;

import dev.boredhuman.commands.ICommand;
import dev.boredhuman.commands.UpdateClientCommand;
import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.client.ClientDataTypes;
import dev.boredhuman.types.client.MonitorState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class CommandHandler implements ICommandHandler {
	private final LinkedList<List<ICommand>> commands = new LinkedList<>();
	private final List<ICommand> outboundCommands = new ArrayList<>();
	private volatile boolean isWaiting;

	@Override
	public List<ICommand> exchange(List<ICommand> commandList) {
		if (commandList.isEmpty()) {
			List<ICommand> commands = new ArrayList<>();
			UpdateClientCommand updateClientCommand = new UpdateClientCommand();
			updateClientCommand.clientDataType = ClientDataTypes.UPDATE_MONITOR;

			MonitorState monitorState = new MonitorState();
			monitorState.monitorWidth = 1280;
			monitorState.monitorHeight = 720;
			updateClientCommand.clientData = monitorState;

			commands.add(updateClientCommand);
			return commands;
		} else {
			// stall if we have more than two frames already queued up
			// or the client is stalled waiting due to a get request
			boolean stall = commandList.get(commandList.size() - 1).type() == CommandTypes.GET_TEXTURE;

			synchronized (this.commands) {
				// if the commands queue is not empty that means we are receiving commands for a frame despite there already being one queued and one in flight
				// which is not the best for latency
				if (!this.commands.isEmpty()) {
					stall = true;
				}
				this.commands.add(new ArrayList<>(commandList));
			}

			if (stall) {
				this.waitForResponse();
			}

			List<ICommand> copy;
			synchronized (this.outboundCommands) {
				copy = new ArrayList<>(this.outboundCommands);
				this.outboundCommands.clear();
			}

			return copy;
		}
	}

	// this will sleep the game thread
	public void waitForResponse() {
		try {
			synchronized (this) {
				this.isWaiting = true;
				this.wait();
			}
		} catch (Throwable err) {
			throw new RuntimeException("Error while waiting for notification", err);
		}
	}

	public void addCommand(ICommand command) {
		synchronized (this.outboundCommands) {
			this.outboundCommands.add(command);
		}
	}

	public void addCommands(List<ICommand> commands) {
		synchronized (this.outboundCommands) {
			this.outboundCommands.addAll(commands);
		}
	}

	// this will wakeup the game thread if its waiting
	public synchronized void finishedProcessingFrame() {
		if (!this.isWaiting) {
			return;
		}
		this.notify();
		this.isWaiting = false;
	}

	public List<ICommand> copyThenClear() {
		synchronized (this.commands) {
			if (this.commands.isEmpty()) {
				return Collections.emptyList();
			} else {
				return this.commands.removeFirst();
			}
		}
	}
}
