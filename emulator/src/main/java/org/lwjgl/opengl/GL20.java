package org.lwjgl.opengl;

import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.state.ProgramState;
import dev.boredhuman.renderer.state.ShaderState;
import dev.boredhuman.renderer.state.VertexArrayState;
import dev.boredhuman.renderer.uniforms.UniformFloat;
import dev.boredhuman.renderer.uniforms.UniformIVec2;
import dev.boredhuman.renderer.uniforms.UniformIVec3;
import dev.boredhuman.renderer.uniforms.UniformIVec4;
import dev.boredhuman.renderer.uniforms.UniformInt;
import dev.boredhuman.renderer.uniforms.UniformMatrix2x2;
import dev.boredhuman.renderer.uniforms.UniformMatrix3x3;
import dev.boredhuman.renderer.uniforms.UniformMatrix4x4;
import dev.boredhuman.renderer.uniforms.UniformVec2;
import dev.boredhuman.renderer.uniforms.UniformVec3;
import dev.boredhuman.renderer.uniforms.UniformVec4;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class GL20 extends GL15 {

	public static void glUniform1fv(int location, FloatBuffer data) {
		UniformFloat uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position));
	}

	public static void glUniform2fv(int location, FloatBuffer data) {
		UniformVec2 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position), data.get(position + 1));
	}

	public static void glUniform3fv(int location, FloatBuffer data) {
		UniformVec3 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position), data.get(position + 1), data.get(position + 2));
	}

	public static void glUniform4fv(int location, FloatBuffer data) {
		UniformVec4 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position), data.get(position + 1), data.get(position + 2), data.get(position + 3));
	}

	public static void glUniform1i(int location, int data) {
		UniformInt uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		uniform.set(data);
	}

	public static void glUniform1iv(int location, IntBuffer data) {
		UniformInt uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		uniform.set(data.get(data.position()));
	}

	public static void glUniform2iv(int location, IntBuffer data) {
		UniformIVec2 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position), data.get(position + 1));
	}

	public static void glUniform3iv(int location, IntBuffer data) {
		UniformIVec3 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position), data.get(position + 1), data.get(position + 2));
	}

	public static void glUniform4iv(int location, IntBuffer data) {
		UniformIVec4 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);
		int position = data.position();

		uniform.set(data.get(position), data.get(position + 1), data.get(position + 2), data.get(position + 3));
	}

	public static void glUniformMatrix2fv(int location, boolean transpose, FloatBuffer data) {
		if (transpose) {
			throw new RuntimeException("Matrix transpose not supported");
		}

		UniformMatrix2x2 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);

		int position = data.position();
		uniform.set(data);
		data.position(position);
	}

	public static void glUniformMatrix3fv(int location, boolean transpose, FloatBuffer data) {
		if (transpose) {
			throw new RuntimeException("Matrix transpose not supported");
		}

		UniformMatrix3x3 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);

		int position = data.position();
		uniform.set(data);
		data.position(position);
	}

	public static void glUniformMatrix4fv(int location, boolean transpose, FloatBuffer data) {
		if (transpose) {
			throw new RuntimeException("Matrix transpose not supported");
		}

		UniformMatrix4x4 uniform = ProgramState.getBoundProgram().getUniformForUpdate(location);

		int position = data.position();
		uniform.set(data);
		data.position(position);
	}

	public static void glAttachShader(int program, int shader) {
		ProgramState.attachShader(program, shader);
	}

	public static int glCreateProgram() {
		return ProgramState.createProgram();
	}

	public static void glDeleteProgram(int program) {
		ProgramState.deleteProgram(program);
	}

	public static int glGetProgrami(int program, int pname) {
		switch (pname) {
			case GLConstants.GL_LINK_STATUS:
				return GLConstants.GL_TRUE;
			default:
				throw new RuntimeException(String.format("Unsupported get program parameter %d\n", pname));
		}
	}

	public static void glEnableVertexAttribArray(int index) {
		VertexArrayState.setVertexArrayEnabled(index, true);
	}

	public static void glDisableVertexAttribArray(int index) {
		VertexArrayState.setVertexArrayEnabled(index, false);
	}

	public static void glBindAttribLocation(int program, int index, CharSequence name) {
		ProgramState.bindAttributeLocation(program, index, name);
	}

	public static void glDeleteShader(int shader) {
		ShaderState.deleteShader(shader);
	}

	public static void glCompileShader(int shader) {
		// NO-OP
	}

	public static String glGetShaderInfoLog(int shader, int pname) {
		return "";
	}

	public static void glLinkProgram(int program) {
		ProgramState.linkProgram(program);
	}

	public static void glVertexAttribPointer(int index, int size, int type, boolean normalized, int stride, long pointer) {
		VertexArrayState.vertexAttribPointer(index, size, type, normalized, stride, pointer, false);
	}

	public static int glGetShaderi(int shader, int pname) {
		switch (pname) {
			case GLConstants.GL_COMPILE_STATUS:
				return GLConstants.GL_TRUE;
			default:
				throw new RuntimeException(String.format("getShader pname %d not supported", pname));
		}
	}

	public static void glUseProgram(int program) {
		ProgramState.useProgram(program);
	}

	public static String glGetProgramInfoLog(int program, int pname) {
		return "";
	}

	public static int glCreateShader(int shader) {
		return ShaderState.createShader(shader);
	}

	public static int glGetUniformLocation(int program, CharSequence uniformName) {
		return ProgramState.getUniformLocation(program, uniformName);
	}

	public static int glGetAttribLocation(int program, CharSequence attributeName) {
		return ProgramState.getAttributeLocation(program, attributeName);
	}
}
