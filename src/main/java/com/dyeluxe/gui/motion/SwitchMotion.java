package com.dyeluxe.gui.motion;

import com.dyeluxe.render.Easing;

public final class SwitchMotion {
	private static final double RATE = 14;
	private static final double CLOSE_ENOUGH = 0.002;

	private double shown = Double.NaN;

	public double follow(boolean on, boolean isCurrentPage, double seconds) {
		double target = on ? 1 : 0;
		double now = Double.isNaN(shown) ? target : shown;
		if (!isCurrentPage) return now;
		now += (target - now) * Easing.follow(seconds, RATE);
		if (Math.abs(target - now) < CLOSE_ENOUGH) now = target;
		return shown = now;
	}
}
