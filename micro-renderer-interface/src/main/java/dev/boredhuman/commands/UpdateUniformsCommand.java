package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.UniformUpdate;

import java.util.List;

public class UpdateUniformsCommand implements ICommand {
	public int programIdentifier;
	public List<UniformUpdate> updates;

	@Override
	public int type() {
		return CommandTypes.UPDATE_UNIFORMS;
	}
}
