package org.lwjgl.system;

// <T:Lorg/lwjgl/system/Struct;SELF:Lorg/lwjgl/system/StructBuffer<TT;TSELF;>;>Lorg/lwjgl/system/CustomBuffer<TSELF;>;Ljava/lang/Iterable<TT;>;
@SuppressWarnings("rawtypes")
public abstract class StructBuffer extends CustomBuffer<StructBuffer> implements Iterable {

	public StructBuffer(long address, int capacity) {
		super(address, capacity);
	}
}
