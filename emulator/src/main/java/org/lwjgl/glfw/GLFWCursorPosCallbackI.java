package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWCursorPosCallbackI extends CallbackI.V {

	void invoke(long arg0, double arg1, double arg2);

}
