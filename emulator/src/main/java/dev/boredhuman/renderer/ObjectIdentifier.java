package dev.boredhuman.renderer;

public class ObjectIdentifier {
	private int identifier;

	public ObjectIdentifier(int identifier) {
		this.identifier = identifier;
	}

	public void invalidate() {
		this.identifier = 0;
	}

	public boolean isValid() {
		return this.identifier != 0;
	}

	public int get() {
		return this.identifier;
	}
}
