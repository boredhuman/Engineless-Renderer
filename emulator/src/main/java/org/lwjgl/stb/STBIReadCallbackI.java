package org.lwjgl.stb;

import org.lwjgl.system.CallbackI;

public interface STBIReadCallbackI extends CallbackI.I {

	int invoke(long arg0, long arg1, int arg2);

}
