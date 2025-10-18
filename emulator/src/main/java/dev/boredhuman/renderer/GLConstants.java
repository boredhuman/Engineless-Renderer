package dev.boredhuman.renderer;

public class GLConstants {

	// region gl types
	public static final int GL_BYTE = 0x1400;
	public static final int GL_UNSIGNED_BYTE = 0x1401;
	public static final int GL_SHORT = 0x1402;
	public static final int GL_UNSIGNED_SHORT = 0x1403;
	public static final int GL_INT = 0x1404;
	public static final int GL_UNSIGNED_INT = 0x1405;
	public static final int GL_FLOAT = 0x1406;
	// endregion

	// region glGetString
	public static final int GL_VENDOR = 7936;
	public static final int GL_RENDERER = 7937;
	public static final int GL_VERSION = 7938;
	public static final int GL_EXTENSIONS = 7939;
	// endregion

	// region texture
	public static final int GL_TEXTURE0 = 33984;
	public static final int GL_TEXTURE_2D = 3553;
	public static final int GL_PROXY_TEXTURE_2D = 32868;
	public static final int GL_CLAMP_TO_EDGE = 33071;
	public static final int GL_REPEAT = 10497;
	public static final int GL_NEAREST = 9728;
	public static final int GL_LINEAR  = 9729;
	public static final int GL_NEAREST_MIPMAP_NEAREST = 9984;
	public static final int GL_LINEAR_MIPMAP_NEAREST = 9985;
	public static final int GL_NEAREST_MIPMAP_LINEAR = 9986;
	public static final int GL_LINEAR_MIPMAP_LINEAR = 9987;
	public static final int GL_TEXTURE_WIDTH = 4096;
	public static final int GL_TEXTURE_HEIGHT = 4097;
	public static final int GL_TEXTURE_MAG_FILTER = 10240;
	public static final int GL_TEXTURE_MIN_FILTER = 10241;
	public static final int GL_TEXTURE_WRAP_S = 10242;
	public static final int GL_TEXTURE_WRAP_T = 10243;
	public static final int GL_TEXTURE_MIN_LOD = 33082;
	public static final int GL_TEXTURE_MAX_LOD = 33083;
	public static final int GL_TEXTURE_MAX_LEVEL  = 33085;
	public static final int GL_TEXTURE_LOD_BIAS = 34049;
	public static final int GL_TEXTURE_COMPARE_MODE = 34892;
	// endregion

	// region glPixelStorei
	public static final int GL_UNPACK_ROW_LENGTH = 3314;
	public static final int GL_UNPACK_SKIP_ROWS = 3315;
	public static final int GL_UNPACK_SKIP_PIXELS = 3316;
	public static final int GL_UNPACK_ALIGNMENT = 3317;
	public static final int GL_PACK_ROW_LENGTH = 3330;
	public static final int GL_PACK_SKIP_ROWS = 3331;
	public static final int GL_PACK_SKIP_PIXELS = 3332;
	public static final int GL_PACK_ALIGNMENT = 3333;
	// endregion

	// region buffer targets
	public static final int GL_ARRAY_BUFFER = 34962;
	public static final int GL_ELEMENT_BUFFER = 34963;
	public static final int GL_PIXEL_PACK_BUFFER = 35051;
	public static final int GL_PIXEL_UNPACK_BUFFER = 35052;
	public static final int GL_DYNAMIC_DRAW = 35048;
	public static final int GL_STATIC_DRAW = 35044;
	// endregion

	// region limits
	public static final int GL_MAX_TEXTURE_SIZE = 3379;
	// endregion

	// region texture formats
	public static final int GL_RGBA8 = 32856;
	public static final int GL_RGBA = 0x1908;
	public static final int GL_DEPTH_COMPONENT = 6402;
	// endregion

	// region framebuffer
	public static final int GL_FRAMEBUFFER = 36160;
	public static final int GL_READ_FRAMEBUFFER = 36008;
	public static final int GL_DRAW_FRAMEBUFFER = 36009;
	public static final int GL_COLOR_ATTACHMENT0 = 36064;
	public static final int GL_DEPTH_ATTACHMENT = 36096;
	public static final int GL_FRAMEBUFFER_COMPLETE = 36053;
	public static final int GL_DEPTH_BUFFER_BIT = 256;
	public static final int GL_COLOR_BUFFER_BIT = 16384;
	public static final int GL_STENCIL_BUFFER_BIT = 1024;
	// endregion

	// region misc
	public static final int GL_NO_ERROR = 0;
	public static final int GL_TRUE  = 1;
	public static final int GL_FALSE = 0;
	// endregion

	// region rasterizer
	// region blend rasterizer
	public static final int GL_BLEND = 3042;
	public static final int GL_ZERO = 0;
	public static final int GL_ONE = 1;
	public static final int GL_SRC_COLOR = 768;
	public static final int GL_ONE_MINUS_SRC_COLOR = 769;
	public static final int GL_DST_COLOR = 774;
	public static final int GL_ONE_MINUS_DST_COLOR = 775;
	public static final int GL_SRC_ALPHA = 770;
	public static final int GL_ONE_MINUS_SRC_ALPHA = 771;
	public static final int GL_DST_ALPHA = 772;
	public static final int GL_ONE_MINUS_DST_ALPHA = 773;
	public static final int GL_FUNC_ADD = 32774;
	public static final int GL_FUNC_SUBTRACT = 32778;
	public static final int GL_FUNC_REVERSE_SUBTRACT = 32779;
	public static final int GL_MIN = 32775;
	public static final int GL_MAX = 32776;
	// endregion

	public static final int GL_POLYGON_OFFSET_FILL = 32823;
	public static final int GL_SCISSOR_TEST = 3089;
	public static final int GL_DEPTH_TEST = 2929;
	public static final int GL_CULL_FACE = 2884;
	public static final int GL_COLOR_LOGIC_OP = 3058;

	public static final int GL_CLEAR = 0x1500;
	public static final int GL_AND = 0x1501;
	public static final int GL_AND_REVERSE = 0x1502;
	public static final int GL_COPY = 0x1503;
	public static final int GL_AND_INVERTED = 0x1504;
	public static final int GL_NOOP = 0x1505;
	public static final int GL_XOR = 0x1506;
	public static final int GL_OR = 0x1507;
	public static final int GL_NOR = 0x1508;
	public static final int GL_EQUIV = 0x1509;
	public static final int GL_INVERT = 0x150A;
	public static final int GL_OR_REVERSE = 0x150B;
	public static final int GL_COPY_INVERTED = 0x150C;
	public static final int GL_OR_INVERTED = 0x150D;
	public static final int GL_NAND = 0x150E;
	public static final int GL_SET = 0x150F;
	// endregion

	// region condition
	public static final int GL_NEVER = 0x200;
	public static final int GL_LESS = 0x201;
	public static final int GL_EQUAL = 0x202;
	public static final int GL_LEQUAL = 0x203;
	public static final int GL_GREATER = 0x204;
	public static final int GL_NOTEQUAL = 0x205;
	public static final int GL_GEQUAL = 0x206;
	public static final int GL_ALWAYS = 0x207;
	// endregion

	// region program
	public static final int GL_VERTEX_SHADER = 35633;
	public static final int GL_FRAGMENT_SHADER = 35632;
	public static final int GL_COMPILE_STATUS = 35713;
	public static final int GL_LINK_STATUS = 35714;
	// endregion

	// region topology
	public static final int GL_POINTS = 0;
	public static final int GL_LINES = 1;
	public static final int GL_LINE_STRIP = 3;
	public static final int GL_TRIANGLES = 4;
	public static final int GL_TRIANGLE_STRIP = 5;
	public static final int GL_TRIANGLE_FAN = 6;
	// endregion
}
