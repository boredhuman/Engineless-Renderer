package dev.boredhuman.renderer.uniforms;

public class UniformUtil {
	public static AbstractUniform getUniform(String type) {
		switch (type) {
			case "float":
				return new UniformFloat();
			case "vec2":
				return new UniformVec2();
			case "vec3":
				return new UniformVec3();
			case "vec4":
				return new UniformVec4();
			case "int":
				return new UniformInt();
			case "sampler2D":
				return new UniformSampler();
			case "ivec2":
				return new UniformIVec2();
			case "ivec3":
				return new UniformIVec3();
			case "ivec4":
				return new UniformIVec4();
			case "mat2":
				return new UniformMatrix2x2();
			case "mat3":
				return new UniformMatrix3x3();
			case "mat4":
				return new UniformMatrix4x4();
			default:
				throw new RuntimeException(String.format("Unsupported uniform type %s\n", type));
		}
	}
}
