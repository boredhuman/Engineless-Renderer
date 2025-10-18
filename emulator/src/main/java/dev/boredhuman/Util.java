package dev.boredhuman;

public class Util {
	public static long align(long address, int alignment) {
		int mask = alignment - 1;
		long rem = address & mask;
		long flag = (-rem >> 63) & 1;

		long base = address & ~mask;

		return base + flag * alignment;
	}

	public static float clamp(float min, float max, float value) {
		return Math.max(min, Math.min(max, value));
	}
}
