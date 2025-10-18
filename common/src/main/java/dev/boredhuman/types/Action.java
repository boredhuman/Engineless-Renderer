package dev.boredhuman.types;

import com.google.gson.annotations.SerializedName;

public enum Action {
	@SerializedName("allow")
	ALLOW,
	@SerializedName("disallow")
	DISALLOW
}
