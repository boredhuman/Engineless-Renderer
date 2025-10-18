package dev.boredhuman.util;

import dev.boredhuman.types.LogicOperations;
import dev.boredhuman.types.PrimitiveTypes;
import dev.boredhuman.types.TopologyTypes;
import dev.boredhuman.types.raster.BlendFactors;
import dev.boredhuman.types.raster.BlendFunctions;
import dev.boredhuman.types.raster.DepthFunctions;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import java.util.function.Consumer;

public class RendererUtil {
	public static void drainErrors() {
		while (GL11.glGetError() != GL11.GL_NO_ERROR);
	}

	public static void logErrors(Consumer<Integer> errorConsumer) {
		int error;
		while ((error = GL11.glGetError()) != GL11.GL_NO_ERROR) {
			errorConsumer.accept(error);
		}
	}

	public static int getLogicOp(int logicOperation) {
		switch (logicOperation) {
			case LogicOperations.CLEAR:
				return GL11.GL_CLEAR;
			case LogicOperations.AND:
				return GL11.GL_AND;
			case LogicOperations.AND_REVERSE:
				return GL11.GL_AND_REVERSE;
			case LogicOperations.COPY:
				return GL11.GL_COPY;
			case LogicOperations.AND_INVERTED:
				return GL11.GL_AND_INVERTED;
			case LogicOperations.NO_OP:
				return GL11.GL_NOOP;
			case LogicOperations.XOR:
				return GL11.GL_XOR;
			case LogicOperations.OR:
				return GL11.GL_OR;
			case LogicOperations.NOR:
				return GL11.GL_NOR;
			case LogicOperations.EQUIVALENT:
				return GL11.GL_EQUIV;
			case LogicOperations.INVERT:
				return GL11.GL_INVERT;
			case LogicOperations.OR_REVERSE:
				return GL11.GL_OR_REVERSE;
			case LogicOperations.COPY_INVERTED:
				return GL11.GL_COPY_INVERTED;
			case LogicOperations.OR_INVERTED:
				return GL11.GL_OR_INVERTED;
			case LogicOperations.NAND:
				return GL11.GL_NAND;
			case LogicOperations.SET:
				return GL11.GL_SET;
			default:
				throw new RuntimeException(String.format("Unsupported logic operation %d\n", logicOperation));
		}
	}

	public static int getDepthFunc(int depthFunc) {
		switch (depthFunc) {
			case DepthFunctions.NEVER:
				return GL11.GL_NEVER;
			case DepthFunctions.LESS:
				return GL11.GL_LESS;
			case DepthFunctions.EQUAL:
				return GL11.GL_EQUAL;
			case DepthFunctions.LESS_OR_EQUAL:
				return GL11.GL_LEQUAL;
			case DepthFunctions.GREATER:
				return GL11.GL_GREATER;
			case DepthFunctions.NOT_EQUAL:
				return GL11.GL_NOTEQUAL;
			case DepthFunctions.GREATER_OR_EQUAL:
				return GL11.GL_GEQUAL;
			case DepthFunctions.ALWAYS:
				return GL11.GL_ALWAYS;
			default:
				throw new RuntimeException(String.format("Unsupported depth func %d\n", depthFunc));
		}
	}

	public static int getBlendEquation(int equation) {
		switch (equation) {
			case BlendFunctions.ADD:
				return GL14.GL_FUNC_ADD;
			case BlendFunctions.SUBTRACT:
				return GL14.GL_FUNC_SUBTRACT;
			case BlendFunctions.REVERSE_SUBTRACT:
				return GL14.GL_FUNC_REVERSE_SUBTRACT;
			case BlendFunctions.MIN:
				return GL14.GL_MIN;
			case BlendFunctions.MAX:
				return GL14.GL_MAX;
			default:
				throw new RuntimeException(String.format("Unsupported blend equation %d\n", equation));
		}
	}

	public static int getBlendFactor(int factor) {
		switch (factor) {
			case BlendFactors.ZERO:
				return GL11.GL_ZERO;
			case BlendFactors.ONE:
				return GL11.GL_ONE;
			case BlendFactors.SRC_COLOR:
				return GL11.GL_SRC_COLOR;
			case BlendFactors.DST_COLOR:
				return GL11.GL_DST_COLOR;
			case BlendFactors.SRC_ALPHA:
				return GL11.GL_SRC_ALPHA;
			case BlendFactors.DST_ALPHA:
				return GL11.GL_DST_ALPHA;
			case BlendFactors.ONE_MINUS_SRC_COLOR:
				return GL11.GL_ONE_MINUS_SRC_COLOR;
			case BlendFactors.ONE_MINUS_DST_COLOR:
				return GL11.GL_ONE_MINUS_DST_COLOR;
			case BlendFactors.ONE_MINUS_SRC_ALPHA:
				return GL11.GL_ONE_MINUS_SRC_ALPHA;
			case BlendFactors.ONE_MINUS_DST_ALPHA:
				return GL11.GL_ONE_MINUS_DST_ALPHA;
			default:
				throw new RuntimeException(String.format("Unsupported blend factor %d\n", factor));
		}
	}

	public static int primitiveSize(int type) {
		switch (type) {
			case GL11.GL_UNSIGNED_BYTE:
			case GL11.GL_BYTE:
				return 1;
			case GL11.GL_UNSIGNED_SHORT:
			case GL11.GL_SHORT:
				return 2;
			case GL11.GL_UNSIGNED_INT:
			case GL11.GL_INT:
			case GL11.GL_FLOAT:
				return 4;
			default:
				throw new RuntimeException(String.format("Unsupported type %d\n", type));
		}
	}

	public static int getType(int type) {
		switch (type) {
			case PrimitiveTypes.UNSIGNED_BYTE:
				return GL11.GL_UNSIGNED_BYTE;
			case PrimitiveTypes.BYTE:
				return GL11.GL_BYTE;
			case PrimitiveTypes.UNSIGNED_SHORT:
				return GL11.GL_UNSIGNED_SHORT;
			case PrimitiveTypes.SHORT:
				return GL11.GL_SHORT;
			case PrimitiveTypes.UNSIGNED_INT:
				return GL11.GL_UNSIGNED_INT;
			case PrimitiveTypes.INT:
				return GL11.GL_INT;
			case PrimitiveTypes.FLOAT:
				return GL11.GL_FLOAT;
			default:
				throw new RuntimeException(String.format("Unsupported primitive type %d\n", type));
		}
	}

	public static int getTopology(int topologyType) {
		switch (topologyType) {
			case TopologyTypes.POINTS:
				return GL11.GL_POINTS;
			case TopologyTypes.LINES:
				return GL11.GL_LINES;
			case TopologyTypes.LINE_STRIP:
				return GL11.GL_LINE_STRIP;
			case TopologyTypes.TRIANGLES:
				return GL11.GL_TRIANGLES;
			case TopologyTypes.TRIANGLE_STRIP:
				return GL11.GL_TRIANGLE_STRIP;
			case TopologyTypes.TRIANGLE_FAN:
				return GL11.GL_TRIANGLE_FAN;
			default:
				throw new RuntimeException(String.format("Unsupported topology type %d\n", topologyType));
		}
	}
}
