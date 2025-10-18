package dev.boredhuman.renderer.objects;

public class VertexArrayObject {
	public final VertexAttribSlot[] slots = new VertexAttribSlot[16];
	public int enabledSlots;
	public final int[] buffers = new int[16];
	public final int[] strides = new int[16];
	public int[] currentBufferIndices;
	public int[] currentBufferStrides;
	public int elementBuffer;
	public boolean shouldCheck = true;
	public boolean shouldCheckBuffers = true;
	public int liveIdentifier;

	public VertexAttribSlot getSlot(int index) {
		VertexAttribSlot attribSlot = this.slots[index];

		if (attribSlot == null) {
			return this.slots[index] = new VertexAttribSlot();
		}

		return attribSlot;
	}

	public void enableSlot(int index) {
		this.enabledSlots |= (1 << index);
	}

	public void disableSlot(int index) {
		this.enabledSlots &= ~(1 << index);
	}

	public static class VertexAttribSlot {
		public int liveSize;
		public int size;
		public int liveType;
		public int type;
		public boolean liveNormalized;
		public boolean normalized;
		public long liveOffset;
		public long offset;
		public boolean liveInteger;
		public boolean integer;

		public boolean isDirty() {
			return this.liveSize != this.size || this.liveType != this.type || this.liveNormalized != this.normalized
				|| this.liveOffset != this.offset || this.liveInteger != this.integer;
		}

		public void swap() {
			this.liveSize = this.size;
			this.liveType = this.type;
			this.liveNormalized = this.normalized;
			this.liveOffset = this.offset;
			this.liveInteger = this.integer;
		}
	}
}
