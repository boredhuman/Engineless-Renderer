package dev.boredhuman.gl;

import dev.boredhuman.commands.CreateProgramCommand;
import dev.boredhuman.commands.UpdateUniformsCommand;
import dev.boredhuman.types.ProgramAttribute;
import dev.boredhuman.types.UniformDefinition;
import dev.boredhuman.types.UniformTypes;
import dev.boredhuman.types.UniformUpdate;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgramManager {
	public final Map<Integer, Program> programMap = new HashMap<>();

	public void createProgram(CreateProgramCommand command) {
		int program = GL20.glCreateProgram();

		int vertexShader = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
		GL20.glShaderSource(vertexShader, command.vertexSource);
		GL20.glCompileShader(vertexShader);
		if (GL20.glGetShaderi(vertexShader, GL20.GL_COMPILE_STATUS) != GL11.GL_TRUE) {
			throw new RuntimeException(String.format("Shader failed to compile %s\n", GL20.glGetShaderInfoLog(vertexShader)));
		}

		int fragmentShader = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
		GL20.glShaderSource(fragmentShader, command.fragmentSource);
		GL20.glCompileShader(fragmentShader);
		if (GL20.glGetShaderi(fragmentShader, GL20.GL_COMPILE_STATUS) != GL11.GL_TRUE) {
			throw new RuntimeException(String.format("Shader failed to compile %s\n", GL20.glGetShaderInfoLog(fragmentShader)));
		}

		GL20.glAttachShader(program, vertexShader);
		GL20.glAttachShader(program, fragmentShader);

		List<ProgramAttribute> attributes = command.attributes;

		for (ProgramAttribute attribute : attributes) {
			GL20.glBindAttribLocation(program, attribute.location, attribute.name);
		}

		GL20.glLinkProgram(program);

		Map<Integer, UniformInfo> uniformConversionMap = new HashMap<>();

		for (UniformDefinition uniform : command.uniforms) {
			int location = GL20.glGetUniformLocation(program, uniform.name);

			uniformConversionMap.put(uniform.identifier, new UniformInfo(location, uniform.uniformType));
		}

		Program programObject = new Program();
		programObject.program = program;
		programObject.uniformConversion = uniformConversionMap;

		this.programMap.put(command.identifier, programObject);

		GL20.glDeleteShader(vertexShader);
		GL20.glDeleteShader(fragmentShader);
	}

	public void deleteProgram(int identifier) {
		Program program = this.programMap.remove(identifier);

		if (program == null) {
			System.out.printf("Failed to find progrm %s\n", identifier);
			return;
		}

		GL20.glDeleteProgram(program.program);
	}

	public void updateUniforms(UpdateUniformsCommand command) {
		Program program = this.programMap.get(command.programIdentifier);

		GL20.glUseProgram(program.program);

		for (UniformUpdate update : command.updates) {
			int identifier = update.identifier;
			UniformInfo uniformInfo = program.uniformConversion.get(identifier);
			int location = uniformInfo.location;

			ByteBuffer wrapped = ByteBuffer.wrap(update.data).order(ByteOrder.nativeOrder());

			switch (uniformInfo.type) {
				case UniformTypes.FLOAT:
					GL20.glUniform1f(location, wrapped.getFloat(0));
					break;
				case UniformTypes.VEC2:
					GL20.glUniform2f(location, wrapped.getFloat(0), wrapped.getFloat(4));
					break;
				case UniformTypes.VEC3:
					GL20.glUniform3f(location, wrapped.getFloat(0), wrapped.getFloat(4), wrapped.getFloat(8));
					break;
				case UniformTypes.VEC4:
					GL20.glUniform4f(location, wrapped.getFloat(0), wrapped.getFloat(4), wrapped.getFloat(8), wrapped.getFloat(12));
					break;
				case UniformTypes.SAMPLER_2D:
				case UniformTypes.INT:
					GL20.glUniform1i(location, wrapped.getInt(0));
					break;
				case UniformTypes.IVEC2:
					GL20.glUniform2i(location, wrapped.getInt(0), wrapped.getInt(1));
					break;
				case UniformTypes.IVEC3:
					GL20.glUniform3i(location, wrapped.getInt(0), wrapped.getInt(4), wrapped.getInt(8));
					break;
				case UniformTypes.IVEC4:
					GL20.glUniform4i(location, wrapped.getInt(0), wrapped.getInt(4), wrapped.getInt(8), wrapped.getInt(12));
					break;
				case UniformTypes.MAT2: {
					float[] matrix = new float[4];
					wrapped.asFloatBuffer().get(matrix);
					GL20.glUniformMatrix2fv(location, false, matrix);
				}
					break;
				case UniformTypes.MAT3: {
					float[] matrix = new float[9];
					wrapped.asFloatBuffer().get(matrix);
					GL20.glUniformMatrix3fv(location, false, matrix);
				}
					break;
				case UniformTypes.MAT4: {
					float[] matrix = new float[16];
					wrapped.asFloatBuffer().get(matrix);
					GL20.glUniformMatrix4fv(location, false, matrix);
				}
					break;
				default:
					throw new RuntimeException(String.format("Unsupported uniform type %d\n", uniformInfo.type));
			}
		}
	}

	public int getHandle(int programIdentifier) {
		return this.programMap.get(programIdentifier).program;
	}

	public static class Program {
		public int program;
		public Map<Integer, UniformInfo> uniformConversion;
	}

	public static class UniformInfo {
		public final int location;
		public final int type;

		public UniformInfo(int location, int type) {
			this.location = location;
			this.type = type;
		}
	}
}
