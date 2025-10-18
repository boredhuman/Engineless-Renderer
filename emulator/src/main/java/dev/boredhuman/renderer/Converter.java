package dev.boredhuman.renderer;

import dev.boredhuman.types.BufferUsage;
import dev.boredhuman.types.FilterTypes;
import dev.boredhuman.types.LogicOperations;
import dev.boredhuman.types.PrimitiveTypes;
import dev.boredhuman.types.TextureFormats;
import dev.boredhuman.types.TopologyTypes;
import dev.boredhuman.types.UniformTypes;
import dev.boredhuman.types.WrapTypes;
import dev.boredhuman.types.raster.BlendFactors;
import dev.boredhuman.types.raster.BlendFunctions;
import dev.boredhuman.types.raster.DepthFunctions;

public class Converter {
	public static int topology(int topology) {
		switch (topology) {
			case GLConstants.GL_POINTS:
				return TopologyTypes.POINTS;
			case GLConstants.GL_LINES:
				return TopologyTypes.LINES;
			case GLConstants.GL_LINE_STRIP:
				return TopologyTypes.LINE_STRIP;
			case GLConstants.GL_TRIANGLES:
				return TopologyTypes.TRIANGLES;
			case GLConstants.GL_TRIANGLE_STRIP:
				return TopologyTypes.TRIANGLE_STRIP;
			case GLConstants.GL_TRIANGLE_FAN:
				return TopologyTypes.TRIANGLE_FAN;
			default:
				throw new RuntimeException(String.format("Unsupported topology %d\n", topology));
		}
	}

	public static int convertToUniformConstant(String type) {
		switch (type) {
			case "float":
				return UniformTypes.FLOAT;
			case "vec2":
				return UniformTypes.VEC2;
			case "vec3":
				return UniformTypes.VEC3;
			case "vec4":
				return UniformTypes.VEC4;
			case "int":
				return UniformTypes.INT;
			case "ivec2":
				return UniformTypes.IVEC2;
			case "ivec3":
				return UniformTypes.IVEC3;
			case "ivec4":
				return UniformTypes.IVEC4;
			case "mat2":
				return UniformTypes.MAT2;
			case "mat3":
				return UniformTypes.MAT3;
			case "mat4":
				return UniformTypes.MAT4;
			case "sampler2D":
				return UniformTypes.SAMPLER_2D;
			default:
				throw new RuntimeException(String.format("Unsupported uniform type %s\n", type));
		}
	}

	public static int convertToBufferUsage(int usage) {
		switch (usage) {
			case GLConstants.GL_DYNAMIC_DRAW:
				return BufferUsage.DYNAMIC_DRAW;
			case GLConstants.GL_STATIC_DRAW:
				return BufferUsage.STATIC_DRAW;
			default:
				throw new RuntimeException(String.format("Buffer usage %d not supported\n", usage));
		}
	}

	public static int convertToTextureFormat(int format, int type) {
		if (format == GLConstants.GL_RGBA && type == GLConstants.GL_UNSIGNED_BYTE) {
			return TextureFormats.RGBA8_UNORM;
		} else if (format == GLConstants.GL_DEPTH_COMPONENT && type == GLConstants.GL_FLOAT) {
			return TextureFormats.DEPTH_FLOAT;
		} else {
			throw new RuntimeException(String.format("Unsupported texture format %d %d\n", format, type));
		}
	}

	public static int convertBlendFactor(int factor) {
		switch (factor) {
			case GLConstants.GL_ZERO:
				return BlendFactors.ZERO;
			case GLConstants.GL_ONE:
				return BlendFactors.ONE;
			case GLConstants.GL_SRC_COLOR:
				return BlendFactors.SRC_COLOR;
			case GLConstants.GL_ONE_MINUS_SRC_COLOR:
				return BlendFactors.ONE_MINUS_SRC_COLOR;
			case GLConstants.GL_DST_COLOR:
				return BlendFactors.DST_COLOR;
			case GLConstants.GL_ONE_MINUS_DST_COLOR:
				return BlendFactors.ONE_MINUS_DST_COLOR;
			case GLConstants.GL_SRC_ALPHA:
				return BlendFactors.SRC_ALPHA;
			case GLConstants.GL_ONE_MINUS_SRC_ALPHA:
				return BlendFactors.ONE_MINUS_SRC_ALPHA;
			case GLConstants.GL_DST_ALPHA:
				return BlendFactors.DST_ALPHA;
			case GLConstants.GL_ONE_MINUS_DST_ALPHA:
				return BlendFactors.ONE_MINUS_DST_ALPHA;
			default:
				throw new RuntimeException(String.format("Unsupported blend factor %d\n", factor));
		}
	}

	public static int convertBlendFunc(int blendFunc) {
		switch (blendFunc) {
			case GLConstants.GL_FUNC_ADD:
				return BlendFunctions.ADD;
			case GLConstants.GL_FUNC_SUBTRACT:
				return BlendFunctions.SUBTRACT;
			case GLConstants.GL_FUNC_REVERSE_SUBTRACT:
				return BlendFunctions.REVERSE_SUBTRACT;
			case GLConstants.GL_MIN:
				return BlendFunctions.MIN;
			case GLConstants.GL_MAX:
				return BlendFunctions.MAX;
			default:
				throw new RuntimeException(String.format("Unsupported blend func %d\n", blendFunc));
		}
	}

	public static int convertDepthFunc(int depthFunc) {
		switch (depthFunc) {
			case GLConstants.GL_NEVER:
				return DepthFunctions.NEVER;
			case GLConstants.GL_LESS:
				return DepthFunctions.LESS;
			case GLConstants.GL_EQUAL:
				return DepthFunctions.EQUAL;
			case GLConstants.GL_LEQUAL:
				return DepthFunctions.LESS_OR_EQUAL;
			case GLConstants.GL_GREATER:
				return DepthFunctions.GREATER;
			case GLConstants.GL_NOTEQUAL:
				return DepthFunctions.NOT_EQUAL;
			case GLConstants.GL_GEQUAL:
				return DepthFunctions.GREATER_OR_EQUAL;
			case GLConstants.GL_ALWAYS:
				return DepthFunctions.ALWAYS;
			default:
				throw new RuntimeException(String.format("Unsupported depth func %d\n", depthFunc));
		}
	}

	public static int convertPrimitiveType(int type) {
		switch (type) {
			case GLConstants.GL_UNSIGNED_BYTE:
				return PrimitiveTypes.UNSIGNED_BYTE;
			case GLConstants.GL_BYTE:
				return PrimitiveTypes.BYTE;
			case GLConstants.GL_UNSIGNED_SHORT:
				return PrimitiveTypes.UNSIGNED_SHORT;
			case GLConstants.GL_SHORT:
				return PrimitiveTypes.SHORT;
			case GLConstants.GL_UNSIGNED_INT:
				return PrimitiveTypes.UNSIGNED_INT;
			case GLConstants.GL_INT:
				return PrimitiveTypes.INT;
			case GLConstants.GL_FLOAT:
				return PrimitiveTypes.FLOAT;
			default:
				throw new RuntimeException(String.format("Unsupported primitive type %d\n", type));
		}
	}

	public static int convertFilterType(int filter) {
		switch (filter) {
			case GLConstants.GL_LINEAR:
				return FilterTypes.LINEAR;
			case GLConstants.GL_NEAREST:
				return FilterTypes.NEAREST;
			case GLConstants.GL_NEAREST_MIPMAP_LINEAR:
				return FilterTypes.NEAREST_MIP_LINEAR;
			case GLConstants.GL_NEAREST_MIPMAP_NEAREST:
				return FilterTypes.NEAREST_MIP_NEAREST;
			case GLConstants.GL_LINEAR_MIPMAP_LINEAR:
				return FilterTypes.LINEAR_MIP_LINEAR;
			case GLConstants.GL_LINEAR_MIPMAP_NEAREST:
				return FilterTypes.LINEAR_MIP_NEAREST;
			default:
				throw new RuntimeException(String.format("Unsupported filter %d\n", filter));
		}
	}

	public static int convertWrapType(int wrap) {
		switch (wrap) {
			case GLConstants.GL_CLAMP_TO_EDGE:
				return WrapTypes.CLAMP_TO_EDGE;
			case GLConstants.GL_REPEAT:
				return WrapTypes.REPEAT;
			default:
				throw new RuntimeException(String.format("Unsupported wrap %d\n", wrap));
		}
	}

	public static int convertLogicOperation(int logicOperation) {
		switch (logicOperation) {
			case GLConstants.GL_CLEAR:
				return LogicOperations.CLEAR;
			case GLConstants.GL_AND:
				return LogicOperations.AND;
			case GLConstants.GL_AND_REVERSE:
				return LogicOperations.AND_REVERSE;
			case GLConstants.GL_COPY:
				return LogicOperations.COPY;
			case GLConstants.GL_AND_INVERTED:
				return LogicOperations.AND_INVERTED;
			case GLConstants.GL_NOOP:
				return LogicOperations.NO_OP;
			case GLConstants.GL_XOR:
				return LogicOperations.XOR;
			case GLConstants.GL_OR:
				return LogicOperations.OR;
			case GLConstants.GL_NOR:
				return LogicOperations.NOR;
			case GLConstants.GL_EQUIV:
				return LogicOperations.EQUIVALENT;
			case GLConstants.GL_INVERT:
				return LogicOperations.INVERT;
			case GLConstants.GL_OR_REVERSE:
				return LogicOperations.OR_REVERSE;
			case GLConstants.GL_COPY_INVERTED:
				return LogicOperations.COPY_INVERTED;
			case GLConstants.GL_OR_INVERTED:
				return LogicOperations.OR_INVERTED;
			case GLConstants.GL_NAND:
				return LogicOperations.NAND;
			case GLConstants.GL_SET:
				return LogicOperations.SET;
			default:
				throw new RuntimeException(String.format("Unsupported logic operation %d\n", logicOperation));
		}
	}
}
