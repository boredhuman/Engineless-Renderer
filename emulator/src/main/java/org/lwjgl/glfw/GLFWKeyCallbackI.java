package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWKeyCallbackI extends CallbackI.V {

	void invoke(long arg0, int arg1, int arg2, int arg3, int arg4);

}
