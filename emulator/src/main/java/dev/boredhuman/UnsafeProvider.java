package dev.boredhuman;

import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

public class UnsafeProvider {
	public static final Unsafe UNSAFE;
	private static final Map<Long, Long> MEMORY_TABLE = new HashMap<>();
	private static long TOTAL_MEM_USE = 0;
	private static final boolean DEBUG = false;
	public static final Map<Long, Throwable> USED_ADDRESSES = new HashMap<>();
	public static final Map<Long, Throwable> FREED_MEMORY = new HashMap<>();

	static {
		try {
			Field[] fields = Unsafe.class.getDeclaredFields();
			Field unsafeField = null;
			for (Field field : fields) {
				if (!field.getType().equals(sun.misc.Unsafe.class)) {
					continue;
				}

				int modifiers = field.getModifiers();
				if (!(Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers))) {
					continue;
				}

				try {
					field.setAccessible(true);
					unsafeField = field;
					break;
				} catch (Exception ignored) {
				}
			}

			UNSAFE = (Unsafe) unsafeField.get(null);
		} catch (Throwable err) {
			throw new RuntimeException("Failed to get unsafe", err);
		}
	}

	public static long reallocateMemory(long address, long newSize) {
		long newAddress = UnsafeProvider.UNSAFE.reallocateMemory(address, newSize);

		if (UnsafeProvider.DEBUG) {
			synchronized (UnsafeProvider.USED_ADDRESSES) {
				if (address != newAddress) {
					if (UnsafeProvider.USED_ADDRESSES.remove(address) == null) {
						Throwable whereFreed = UnsafeProvider.FREED_MEMORY.get(address);
						throw new RuntimeException("Bad free!", whereFreed);
					}
					UnsafeProvider.USED_ADDRESSES.put(newAddress, new Throwable());
					UnsafeProvider.FREED_MEMORY.put(address, new Throwable());
				}
			}
		}

		synchronized (UnsafeProvider.MEMORY_TABLE) {
			Long oldSize = UnsafeProvider.MEMORY_TABLE.remove(address);
			if (oldSize != null) {
				UnsafeProvider.TOTAL_MEM_USE -= oldSize;
				UnsafeProvider.TOTAL_MEM_USE += newSize;
				UnsafeProvider.MEMORY_TABLE.put(newAddress, newSize);
			}
		}

		return newAddress;
	}

	public static void freeMemory(long address) {
		if (UnsafeProvider.DEBUG) {
			synchronized (UnsafeProvider.USED_ADDRESSES) {
				if (UnsafeProvider.USED_ADDRESSES.remove(address) == null) {
					Throwable whereFreed = UnsafeProvider.FREED_MEMORY.get(address);
					throw new RuntimeException("bad free!", whereFreed);
				}
				UnsafeProvider.FREED_MEMORY.put(address, new Throwable());
			}
		}

		Long size;
		synchronized (UnsafeProvider.MEMORY_TABLE) {
			size = UnsafeProvider.MEMORY_TABLE.get(address);
		}
		if (size != null && size > 1024 * 16) {
			UnsafeProvider.TOTAL_MEM_USE -= size;
			if (UnsafeProvider.DEBUG) {
				System.out.printf("big free %d total size %d\n", size, UnsafeProvider.TOTAL_MEM_USE);
			}
		}
		UnsafeProvider.UNSAFE.freeMemory(address);
	}

	public static long allocateMemory(long size) {
		long address = UnsafeProvider.UNSAFE.allocateMemory(size);
		if (size > 1024 * 16) {
			UnsafeProvider.TOTAL_MEM_USE += size;
			if (UnsafeProvider.DEBUG) {
				System.out.printf("big allocation %d total %d\n", size, UnsafeProvider.TOTAL_MEM_USE);
			}
			synchronized (UnsafeProvider.MEMORY_TABLE) {
				UnsafeProvider.MEMORY_TABLE.put(address, size);
			}
		}

		if (UnsafeProvider.DEBUG) {
			synchronized (UnsafeProvider.USED_ADDRESSES) {
				UnsafeProvider.USED_ADDRESSES.put(address, new Throwable());
			}
		}

		return address;
	}

	public static long sumMemory() {
		return UnsafeProvider.MEMORY_TABLE.values().stream().mapToLong(Long::longValue).sum();
	}
}
