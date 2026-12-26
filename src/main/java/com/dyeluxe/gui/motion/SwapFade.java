package com.dyeluxe.gui.motion;

import com.dyeluxe.render.Easing;

public final class SwapFade {
	private static final double FADE_OUT_SECONDS = 0.09;
	private static final double FADE_IN_SECONDS = 0.18;

	private boolean leaving;
	private double progress = 1;

	public void start() {
		leaving = true;
	}

	public boolean leaving() {
		return leaving;
	}

	public boolean swapsNow(double seconds) {
		if (!leaving) {
			progress = Math.min(1, progress + seconds / FADE_IN_SECONDS);
			return false;
		}
		progress = Math.max(0, progress - seconds / FADE_OUT_SECONDS);
		leaving = progress > 0;
		return !leaving;
	}

	public double shown() {
		return Easing.easeOut(progress);
	}
}
