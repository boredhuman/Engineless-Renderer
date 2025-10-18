package dev.boredhuman.types;

public class RasterizerFlags {
	public static final int WRITE_RED = 1;
	public static final int WRITE_GREEN = 2;
	public static final int WRITE_BLUE = 4;
	public static final int WRITE_ALPHA = 8;
	public static final int WRITE_DEPTH = 16;
	public static final int BLEND = 32;
	public static final int SCISSOR_TEST = 64;
	public static final int DEPTH_TEST = 128;
	public static final int CULL = 256;
	public static final int LOGIC_OP = 512;
	public static final int POLYGON_OFFSET_FILL = 1024;
}
