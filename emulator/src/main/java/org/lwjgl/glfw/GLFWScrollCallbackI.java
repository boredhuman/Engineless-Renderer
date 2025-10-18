package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWScrollCallbackI extends CallbackI.V {

	void invoke(long arg0, double arg1, double arg2);

}
