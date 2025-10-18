package org.lwjgl.glfw;

import org.lwjgl.system.CallbackI;

public interface GLFWWindowFocusCallbackI extends CallbackI.V {

	void invoke(long arg0, boolean arg1);

}
