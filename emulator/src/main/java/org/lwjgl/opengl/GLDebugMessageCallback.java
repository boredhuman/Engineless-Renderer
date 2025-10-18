package org.lwjgl.opengl;

import org.lwjgl.system.Callback;

public abstract class GLDebugMessageCallback extends Callback implements GLDebugMessageCallbackI {

	public GLDebugMessageCallback(long address) {
		super(address);
	}

	public static String getMessage(int arg0, long arg1) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

	public static GLDebugMessageCallback create(GLDebugMessageCallbackI arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
