package com.dyeluxe.gui.motion;

import com.dyeluxe.render.Easing;

import java.util.concurrent.TimeUnit;

public final class Glide {
	private final double lengthNanos;
	private long start;
	private boolean running;

	public Glide(long millis) {
		lengthNanos = TimeUnit.MILLISECONDS.toNanos(millis);
	}

	public void begin(long now) {
		start = now;
		running = true;
	}

	public double progress(long now) {
		if (!running) return 1;
		double passed = Easing.clamp((now - start) / lengthNanos);
		if (passed == 1) running = false;
		return Easing.easeOut(passed);
	}
}
