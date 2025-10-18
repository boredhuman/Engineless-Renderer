package dev.boredhuman.renderer.state;

import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.objects.ShaderObject;

import java.util.HashMap;
import java.util.Map;

public class ShaderState {
	public static final Map<Integer, ShaderObject> SHADER_MAP = new HashMap<>();
	public static int SHADER_IDS = 1;

	public static int createShader(int type) {
		if (type != GLConstants.GL_VERTEX_SHADER && type != GLConstants.GL_FRAGMENT_SHADER) {
			throw new RuntimeException(String.format("Unsupported shader type %d\n", type));
		}

		int id = ShaderState.SHADER_IDS++;

		ShaderObject shaderObject = new ShaderObject();
		shaderObject.type = type;
		ShaderState.SHADER_MAP.put(id, shaderObject);

		return id;
	}

	public static void deleteShader(int shader) {
		ShaderState.SHADER_MAP.remove(shader);
	}

	public static ShaderObject getShader(int shader) {
		return ShaderState.SHADER_MAP.get(shader);
	}
}
