package org.lwjgl.opengl;

import dev.boredhuman.renderer.objects.ShaderObject;
import dev.boredhuman.renderer.state.ShaderState;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryUtil;

public class GL20C {
	public static void nglShaderSource(int shader, int count, long strings, long lengths) {
		ShaderObject shaderObject = ShaderState.getShader(shader);

		StringBuilder shaderCode = new StringBuilder();
		PointerBuffer lengthsBuffer = lengths == 0 ? null : new PointerBuffer(lengths, count);
		PointerBuffer stringsBuffer = new PointerBuffer(strings, count);

		for (int i = 0, len = stringsBuffer.remaining(); i < len; i++) {
			long stringPointer = stringsBuffer.get();
			String string = lengthsBuffer == null ? MemoryUtil.memUTF8(stringPointer) : MemoryUtil.memUTF8(stringPointer, (int) lengthsBuffer.get(i));
			shaderCode.append(string);
		}

		shaderObject.source = shaderCode.toString();
	}

}
