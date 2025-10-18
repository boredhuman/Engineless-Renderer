package dev.boredhuman.renderer.state;

import dev.boredhuman.commands.UpdateSamplerCommand;
import dev.boredhuman.renderer.Converter;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.ObjectIdentifier;

public class SamplerObject {
	private int minFilter = GLConstants.GL_NEAREST_MIPMAP_LINEAR;
	private int magFilter = GLConstants.GL_LINEAR;
	private int wrapS = GLConstants.GL_REPEAT;
	private int wrapT = GLConstants.GL_REPEAT;
	private float LODBias;
	private float minLOD = -1000F;
	private float maxLOD = 1000F;
	private int maxLevel = 1000;
	public long lastUsed = 0;
	public ObjectIdentifier identifier;

	public void setMinFilter(int minFilter) {
		if (this.minFilter == minFilter) {
			return;
		}

		this.minFilter = minFilter;

		this.identifier = null;
	}

	public void setMagFilter(int magFilter) {
		if (this.magFilter == magFilter) {
			return;
		}

		this.magFilter = magFilter;

		this.identifier = null;
	}

	public void setWrapS(int wrapS) {
		if (this.wrapS == wrapS) {
			return;
		}

		this.wrapS = wrapS;

		this.identifier = null;
	}

	public void setWrapT(int wrapT) {
		if (this.wrapT == wrapT) {
			return;
		}

		this.wrapT = wrapT;

		this.identifier = null;
	}

	public void setLODBias(float LODBias) {
		if (this.LODBias == LODBias) {
			return;
		}

		this.LODBias = LODBias;

		this.identifier = null;
	}

	public void setMinLOD(float minLOD) {
		if (this.minLOD == minLOD) {
			return;
		}

		this.minLOD = minLOD;

		this.identifier = null;
	}

	public void setMaxLOD(float maxLOD) {
		if (this.maxLOD == maxLOD) {
			return;
		}

		this.maxLOD = maxLOD;

		this.identifier = null;
	}

	public void setMaxLevel(int maxLevel) {
		if (this.maxLevel == maxLevel) {
			return;
		}

		this.maxLevel = maxLevel;

		this.identifier = null;
	}

	public void get(UpdateSamplerCommand updateSamplerCommand) {
		updateSamplerCommand.minFilter = Converter.convertFilterType(this.minFilter);
		updateSamplerCommand.magFilter = Converter.convertFilterType(this.magFilter);
		updateSamplerCommand.wrapS = Converter.convertWrapType(this.wrapS);
		updateSamplerCommand.wrapT = Converter.convertWrapType(this.wrapT);
		updateSamplerCommand.minLOD = this.minLOD;
		updateSamplerCommand.maxLOD = this.maxLOD;
		updateSamplerCommand.maxLevel = this.maxLevel;
	}

	@Override
	public final boolean equals(Object object) {
		if (!(object instanceof SamplerObject)) {
			return false;
		}

		SamplerObject that = (SamplerObject) object;
		return this.minFilter == that.minFilter && this.magFilter == that.magFilter && this.wrapS == that.wrapS && this.wrapT == that.wrapT &&
			Float.compare(this.LODBias, that.LODBias) == 0 && Float.compare(this.minLOD, that.minLOD) == 0 && Float.compare(this.maxLOD, that.maxLOD) == 0 &&
			Float.compare(this.maxLevel, that.maxLevel) == 0;
	}

	@Override
	public int hashCode() {
		int result = this.minFilter;
		result = 31 * result + this.magFilter;
		result = 31 * result + this.wrapS;
		result = 31 * result + this.wrapT;
		result = 31 * result + Float.hashCode(this.LODBias);
		result = 31 * result + Float.hashCode(this.minLOD);
		result = 31 * result + Float.hashCode(this.maxLOD);
		result = 32 * result + Float.hashCode(this.maxLevel);
		return result;
	}

	public SamplerObject copy() {
		SamplerObject samplerObject = new SamplerObject();
		samplerObject.minFilter = this.minFilter;
		samplerObject.magFilter = this.magFilter;
		samplerObject.wrapS = this.wrapS;
		samplerObject.wrapT = this.wrapT;
		samplerObject.LODBias = this.LODBias;
		samplerObject.minLOD = this.minLOD;
		samplerObject.maxLOD = this.maxLOD;
		samplerObject.maxLevel = this.maxLevel;

		return samplerObject;
	}
}
