package dev.boredhuman.types;

import com.google.gson.annotations.SerializedName;

public enum OSType {
	@SerializedName("osx")
	OSX("osx"),
	@SerializedName("linux")
	LINUX("linux"),
	@SerializedName("windows")
	WINDOWS("windows");

	public final String name;

	OSType(String name) {
		this.name = name;
	}

	public String osName() {
		return this.name;
	}
}
