package dev.boredhuman.renderer;

import java.util.concurrent.TimeUnit;

public class TimedBlock {
	private final String name;
	private int count;
	private long time;
	private long start;

	public TimedBlock(String name) {
		this.name = name;
	}

	public void start() {
		this.start = System.nanoTime();
	}

	public void end() {
		long delta = System.nanoTime() - this.start;
		this.time += delta;
		this.count++;
	}

	public String log() {
		return String.format("%s took %d ms count %d\n", this.name, TimeUnit.NANOSECONDS.toMillis(this.time), this.count);
	}
}
