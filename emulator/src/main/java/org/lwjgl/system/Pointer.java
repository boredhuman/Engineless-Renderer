package org.lwjgl.system;

public interface Pointer {
	int POINTER_SIZE = 8;

	long address();

	abstract class Default implements Pointer {

		protected final long address;

		public Default(long address) {
			this.address = address;
		}
	
		public long address() {
			return this.address;
		}
	
	}

}
