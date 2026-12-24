package com.dyeluxe.gui.motion;

import com.dyeluxe.render.Easing;

public final class HoverGlow {
	private static final double RATE = 18;
	private static final double TOO_FAINT = 0.01;

	private double shown;

	public double follow(boolean over, boolean isCurrentPage, double seconds) {
		if (!isCurrentPage) return shown;
		shown += ((over ? 1 : 0) - shown) * Easing.follow(seconds, RATE);
		if (shown < TOO_FAINT) shown = 0;
		return shown;
	}
}
