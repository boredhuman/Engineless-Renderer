package org.lwjgl.opengl;

import org.lwjgl.system.CallbackI;

public interface GLDebugMessageARBCallbackI extends CallbackI.V {

	void invoke(int arg0, int arg1, int arg2, int arg3, int arg4, long arg5, long arg6);

}
