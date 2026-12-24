package com.dyeluxe.gui.motion;

import com.dyeluxe.render.Easing;

public final class OpeningAnimation {
	private static final double LINE_START = 10;
	private static final double LINE_MILLIS = 80;
	private static final double TABS_START = 50;
	private static final double TAB_STEP = 18;
	private static final double PART_MILLIS = 130;
	private static final double ROW_STEP = 22;
	private static final double ROW_MILLIS = 150;
	private static final double ALL_MILLIS = 400;
	private static final double FADE_MILLIS = 80;
	private static final double NANOS_PER_MILLI = 1e6;
	private static final double PAGE_STEP_PER_TAB = 12;
	private static final double PAGE_AFTER_TABS = 35;
	private static final double HEADING_BEFORE_PAGE = 20;

	private final int tabs;
	private final double pageStart;

	private boolean running = true;
	private long start;
	private double millis;

	public OpeningAnimation(int tabs) {
		this.tabs = tabs;
		pageStart = TABS_START + tabs * PAGE_STEP_PER_TAB + PAGE_AFTER_TABS;
	}

	public void tick(long now) {
		if (!running) return;
		if (start == 0) start = now;
		millis = (now - start) / NANOS_PER_MILLI;
		if (millis > ALL_MILLIS) running = false;
	}

	public boolean running() {
		return running;
	}

	public double window() {
		return running ? Math.min(1, millis / FADE_MILLIS) : 1;
	}

	public double line() {
		return Easing.easeInOut(Easing.clamp((millis - LINE_START) / LINE_MILLIS));
	}

	public double logo() {
		return part(TABS_START, PART_MILLIS);
	}

	public double tab(int index) {
		return part(TABS_START + index * TAB_STEP, PART_MILLIS);
	}

	public double search() {
		return tab(tabs);
	}

	public double heading() {
		return part(pageStart - HEADING_BEFORE_PAGE, PART_MILLIS);
	}

	public double page() {
		return part(pageStart, PART_MILLIS);
	}

	public double row(int index) {
		return part(pageStart + index * ROW_STEP, ROW_MILLIS);
	}

	private double part(double delay, double length) {
		if (!running) return 1;
		return Easing.easeOut(Easing.clamp((millis - delay) / length));
	}
}
