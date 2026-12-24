package com.dyeluxe.gui.tab;

import com.dyeluxe.render.Easing;

import java.util.concurrent.TimeUnit;

public final class TabSwitch {
	private static final long SWITCH_NANOS = TimeUnit.MILLISECONDS.toNanos(275);
	private static final long OLD_PAGE_FADE_NANOS = TimeUnit.MILLISECONDS.toNanos(125);

	private static final double NEW_PAGE_STARTS_AT = 0.3;
	private static Tab saved = Tab.COMPENDIUM;

	private Tab current = saved;
	private Tab previous;
	private long start;
	private long passed;

	public Tab current() {
		return current;
	}

	public Tab previous() {
		return previous;
	}

	public boolean settled() {
		return previous == null;
	}

	public void to(Tab tab) {
		previous = current;
		current = tab;
		saved = tab;
		start = System.nanoTime();
	}

	public void tick(long now) {
		passed = previous == null ? Long.MAX_VALUE : now - start;
	}

	public double previousShown() {
		return passed < OLD_PAGE_FADE_NANOS ? 1 - passed / (double) OLD_PAGE_FADE_NANOS : 0;
	}

	public double currentShown() {
		double switched = passed / (double) SWITCH_NANOS;
		return Easing.easeOut(Easing.clamp((switched - NEW_PAGE_STARTS_AT) / (1 - NEW_PAGE_STARTS_AT)));
	}

	public void finish() {
		if (passed >= SWITCH_NANOS) previous = null;
	}
}
