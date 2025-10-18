package dev.boredhuman.commands;

import dev.boredhuman.types.AttributeIndexDefinition;
import dev.boredhuman.types.CommandTypes;

import java.util.List;

public class UpdateAttributeDefinitionCommand implements ICommand {
	public int identifier;
	public int[] bufferIndices;
	public int[] strides;
	public List<AttributeIndexDefinition> attributeDefinitions;

	@Override
	public int type() {
		return CommandTypes.UPDATE_ATTRIBUTE_DEFINITION;
	}
}
