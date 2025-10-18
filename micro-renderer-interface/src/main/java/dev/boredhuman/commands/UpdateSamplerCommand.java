package dev.boredhuman.commands;

import dev.boredhuman.types.CommandTypes;

public class UpdateSamplerCommand implements ICommand {
	public int identifier;
	/**
	 * {@link dev.boredhuman.types.FilterTypes}
	 */
	public int minFilter;
	public int magFilter;
	/**
	 * {@link dev.boredhuman.types.WrapTypes}
	 */
	public int wrapS;
	public int wrapT;
	public float minLOD;
	public float maxLOD;
	public int maxLevel;

	@Override
	public int type() {
		return CommandTypes.UPDATE_SAMPLER;
	}
}
