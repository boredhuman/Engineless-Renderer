package dev.boredhuman;

import org.lwjgl.system.Pointer;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MemoryObjectManager {
	private static final int CAPACITY = 4096;
	private static final long memory = UnsafeProvider.allocateMemory(Pointer.POINTER_SIZE * MemoryObjectManager.CAPACITY);
	private static final Object[] ADDRESSED_OBJECTS = new Object[MemoryObjectManager.CAPACITY];
	private static final Set<Integer> FREE_ELEMENTS = IntStream.range(0, MemoryObjectManager.CAPACITY).boxed().collect(Collectors.toSet());
	private static final boolean DEBUG = false;

	@SuppressWarnings("unchecked")
	public static <T> T retrieve(long address) {
		synchronized (MemoryObjectManager.class) {
			int elementIndex = (int) ((address - MemoryObjectManager.memory) / Pointer.POINTER_SIZE);

			return (T) MemoryObjectManager.ADDRESSED_OBJECTS[elementIndex];
		}
	}

	public static long store(Object object) {
		synchronized (MemoryObjectManager.class) {
			int freeElement = MemoryObjectManager.freeElement();
			MemoryObjectManager.ADDRESSED_OBJECTS[freeElement] = object;

			long address = MemoryObjectManager.memory + freeElement * Pointer.POINTER_SIZE;
			if (MemoryObjectManager.DEBUG) {
				System.out.printf("storing at 0x%x index %d\n", address, freeElement);
			}
			return address;
		}
	}

	public static void freeObject(long address) {
		synchronized (MemoryObjectManager.class) {
			int elementIndex = (int) ((address - MemoryObjectManager.memory) / Pointer.POINTER_SIZE);

			if (MemoryObjectManager.DEBUG) {
				System.out.printf("freeing 0x%x index %d\n", address, elementIndex);
			}

			if (elementIndex >= MemoryObjectManager.CAPACITY) {
				throw new RuntimeException(String.format("Not an object address %d\n", elementIndex));
			}

			if (MemoryObjectManager.FREE_ELEMENTS.contains(elementIndex)) {
				throw new RuntimeException(String.format("Tried to free already freed object %d\n", elementIndex));
			}

			MemoryObjectManager.FREE_ELEMENTS.add(elementIndex);
			MemoryObjectManager.ADDRESSED_OBJECTS[elementIndex] = null;
		}
	}

	private static int freeElement() {
		int freeIndex = MemoryObjectManager.FREE_ELEMENTS.iterator().next();
		MemoryObjectManager.FREE_ELEMENTS.remove(freeIndex);
		return freeIndex;
	}

}
