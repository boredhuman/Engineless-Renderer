package org.lwjgl.system;

public class MemoryManage {
	public static class DebugAllocator {
		static long untrack(long address) {
			return 0L;
		}
	}
}
