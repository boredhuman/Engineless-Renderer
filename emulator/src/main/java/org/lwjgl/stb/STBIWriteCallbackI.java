package org.lwjgl.stb;

import org.lwjgl.system.CallbackI;

public interface STBIWriteCallbackI extends CallbackI.V {
	void invoke(long context, long data, int size);
}
