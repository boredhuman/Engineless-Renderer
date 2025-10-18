package dev.boredhuman.renderer.state;

import dev.boredhuman.commands.DeleteCommand;
import dev.boredhuman.renderer.GLConstants;
import dev.boredhuman.renderer.Renderer;
import dev.boredhuman.renderer.objects.ProgramObject;
import dev.boredhuman.renderer.objects.ShaderObject;
import dev.boredhuman.types.ResourceTypes;

import java.util.HashMap;
import java.util.Map;

public class ProgramState {
	public final static Map<Integer, ProgramObject> PROGRAM_MAP = new HashMap<>();
	public static int PROGRAM_IDS = 1;
	public static int BOUND_PROGRAM;
	public static int LAST_PROGRAM_ID;
	public static ProgramObject LAST_PROGRAM;

	public static int createProgram() {
		int id = ProgramState.PROGRAM_IDS++;

		ProgramState.PROGRAM_MAP.put(id, new ProgramObject());

		return id;
	}

	public static void deleteProgram(int programIdentifier) {
		ProgramObject program = ProgramState.PROGRAM_MAP.remove(programIdentifier);
		if (program != null && program.live) {
			DeleteCommand deleteCommand = new DeleteCommand();
			deleteCommand.resourceIdentifier = programIdentifier;
			deleteCommand.resourceType = ResourceTypes.PROGRAM;

			Renderer.addCommand(deleteCommand);
		}
	}

	public static void useProgram(int program) {
		ProgramState.BOUND_PROGRAM = program;
	}

	public static void linkProgram(int program) {
		ProgramObject programObject = ProgramState.PROGRAM_MAP.get(program);
		programObject.link();
	}

	public static int getUniformLocation(int program, CharSequence uniformName) {
		ProgramObject programObject = ProgramState.PROGRAM_MAP.get(program);

		Integer uniformLocation = programObject.uniformNameMap.get(uniformName.toString());
		if (uniformLocation == null) {
			// maybe need to give uniforms a default location
			throw new RuntimeException("Could not find uniform location %d\n");
		}

		return uniformLocation;
	}

	public static int getAttributeLocation(int program, CharSequence attributeName) {
		ProgramObject programObject = ProgramState.PROGRAM_MAP.get(program);
		return programObject.getAttributeLocation(attributeName);
	}

	public static void attachShader(int program, int shader) {
		ProgramObject programObject = ProgramState.PROGRAM_MAP.get(program);

		ShaderObject shaderObject = ShaderState.getShader(shader);

		switch (shaderObject.type) {
			case GLConstants.GL_VERTEX_SHADER:
				programObject.vertexShader = shaderObject;
				break;
			case GLConstants.GL_FRAGMENT_SHADER:
				programObject.fragmentShader = shaderObject;
				break;
			default:
				throw new RuntimeException(String.format("Unsupported shader type %d\n", shaderObject.type));
		}
	}

	public static void bindAttributeLocation(int program, int location, CharSequence name) {
		ProgramObject programObject = ProgramState.PROGRAM_MAP.get(program);

		programObject.attributeLocations.put(name, location);
	}

	public static ProgramObject getBoundProgram() {
		if (ProgramState.LAST_PROGRAM_ID == ProgramState.BOUND_PROGRAM) {
			return ProgramState.LAST_PROGRAM;
		}
		return ProgramState.LAST_PROGRAM = ProgramState.PROGRAM_MAP.get(ProgramState.LAST_PROGRAM_ID = ProgramState.BOUND_PROGRAM);
	}

	public static int prepare() {
		int boundProgram = ProgramState.BOUND_PROGRAM;

		ProgramObject programObject = ProgramState.getBoundProgram();
		if (!programObject.live) {
			programObject.live = true;
			programObject.create();
		}

		programObject.prepareUniforms();

		return boundProgram;
	}
}
