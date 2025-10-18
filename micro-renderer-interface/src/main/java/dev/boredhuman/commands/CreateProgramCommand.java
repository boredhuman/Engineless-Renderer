package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;
import dev.boredhuman.types.ProgramAttribute;
import dev.boredhuman.types.UniformDefinition;

import java.util.List;

public class CreateProgramCommand implements ICommand {
	public int identifier;
	public List<UniformDefinition> uniforms;
	public List<ProgramAttribute> attributes;
	public String vertexSource;
	public String fragmentSource;

	@Override
	public int type() {
		return CommandTypes.CREATE_PROGRAM;
	}
}
