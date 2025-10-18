package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWDropCallbackI extends CallbackI.V {

	void invoke(long arg0, int arg1, long arg2);

}
