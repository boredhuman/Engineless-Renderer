package dev.boredhuman;

public class IntStack {
	private int[] elements;
	private int size = 0;

	public IntStack() {
		this.elements = new int[16];
	}

	public void push(int value) {
		int[] elements = this.elements;
		if (elements.length == this.size) {
			this.grow();
		}

		elements[this.size++] = value;
	}

	public int pop() {
		return this.elements[--this.size];
	}

	public void grow() {
		int[] elements = this.elements;
		int len = elements.length;
		int[] newElements = new int[len * 2];

		System.arraycopy(elements, 0, newElements, 0, len);

		this.elements = newElements;
	}
}
