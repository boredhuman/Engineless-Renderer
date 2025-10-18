package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWErrorCallbackI extends CallbackI.V {

	void invoke(int arg0, long arg1);

}
