package com.dyeluxe.gui.motion;

import com.dyeluxe.render.Easing;

public final class SmoothScroll {
	private static final double FOLLOW_SPEED = 16;
	private static final double CLOSE_ENOUGH = 0.5;

	private int target;
	private double shown;

	public boolean canMoveBy(int pixels, int max) {
		return Math.clamp((long) target + pixels, 0, max) != target;
	}

	public void moveBy(int pixels, int max) {
		target += pixels;
		keepTargetWithin(max);
	}

	public void slideToTop() {
		target = 0;
	}

	public void jumpToTop() {
		target = 0;
		shown = 0;
	}

	public void keepTargetWithin(int max) {
		target = Math.max(0, Math.min(target, max));
	}

	public void keepShownWithin(int max) {
		shown = Math.max(0, Math.min(shown, max));
	}

	public void follow(double seconds) {
		shown += (target - shown) * Easing.follow(seconds, FOLLOW_SPEED);
		if (Math.abs(target - shown) < CLOSE_ENOUGH) shown = target;
	}

	public int pixels() {
		return (int) Math.round(shown);
	}

	public double share(int max) {
		return Math.min(1, shown / max);
	}
}
