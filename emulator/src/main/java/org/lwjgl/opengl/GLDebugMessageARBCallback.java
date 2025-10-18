package org.lwjgl.opengl;

import org.lwjgl.system.Callback;

public abstract class GLDebugMessageARBCallback extends Callback implements GLDebugMessageARBCallbackI {

	public GLDebugMessageARBCallback(long address) {
		super(address);
	}

	public static GLDebugMessageARBCallback create(GLDebugMessageARBCallbackI arg0) {
		throw new UnsupportedOperationException("Not implemented yet!");
	}

}
