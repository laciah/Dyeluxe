package com.dyeluxe.gui.motion;

public final class FrameClock {
	private static final double LONGEST_FRAME = 0.1;
	private static final double NANOS_PER_SECOND = 1e9;

	private long now;
	private long last;
	private double seconds;

	public void tick() {
		now = System.nanoTime();
		seconds = last == 0 ? 0 : Math.min(LONGEST_FRAME, (now - last) / NANOS_PER_SECOND);
		last = now;
	}

	public long now() {
		return now;
	}

	public double seconds() {
		return seconds;
	}
}
