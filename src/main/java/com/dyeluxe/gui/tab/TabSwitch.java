package com.dyeluxe.gui.tab;

import com.dyeluxe.gui.motion.Glide;

public final class TabSwitch {
	private static final int FADE_MILLIS = 120;
	private static Tab saved = Tab.COMPENDIUM;

	private final Glide fade = new Glide(FADE_MILLIS);
	private Tab current = saved;
	private Tab previous;
	private double shown = 1;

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
		fade.begin(System.nanoTime());
	}

	public void tick(long now) {
		shown = fade.progress(now);
	}

	public double previousShown() {
		return 1 - shown;
	}

	public double currentShown() {
		return shown;
	}

	public void finish() {
		if (shown == 1) previous = null;
	}
}
