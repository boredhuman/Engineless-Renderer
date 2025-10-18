package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWFramebufferSizeCallbackI extends CallbackI.V {

	void invoke(long arg0, int arg1, int arg2);

}
