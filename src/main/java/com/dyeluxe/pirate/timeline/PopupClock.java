package com.dyeluxe.pirate.timeline;

import com.dyeluxe.effect.BlockBreak;

public final class PopupClock {
	public static final double LENGTH = 10;
	public static final double AURA = 1.15;
	public static final double REVEAL = 2.0;
	public static final double BREAK = 1.75;
	private static final double BREAK_ENDS = BREAK + BlockBreak.LIFE;
	private static final double SCREENSHOT = 3.6;
	private static final double SCREENSHOT_BEFORE_BREAK = BREAK - .06;
	private static final double LATEST_HELMET_RESULT = 1.0;

	private static final double CARD_LANDS = 1.2;
	private static final double CARD_SHRINKS = 4.2;
	private static final double SHRINK_CARD_TIME = 5.1;
	private static final double SLOWER_PART_SPEED = (SHRINK_CARD_TIME - CardMotion.LAND_AT) / (CARD_SHRINKS - CARD_LANDS);

	private static final double TEXT_COMES_LATER_BY = .13;
	private static final double WINGS_COME_LATER_BY = .32;
	private static final double GHOST_COMES_LATER_BY = .52;

	private PopupClock() {}

	public static double cardTime(double seconds) {
		if (seconds <= CARD_LANDS) return seconds * CardMotion.LAND_AT / CARD_LANDS;
		if (seconds <= CARD_SHRINKS) return CardMotion.LAND_AT + (seconds - CARD_LANDS) * SLOWER_PART_SPEED;
		return SHRINK_CARD_TIME + (seconds - CARD_SHRINKS);
	}

	public static double textTime(double seconds) {
		return seconds - TEXT_COMES_LATER_BY;
	}

	public static double wingTime(double seconds) {
		return seconds - WINGS_COME_LATER_BY;
	}

	public static double ghostTime(double seconds) {
		return seconds - GHOST_COMES_LATER_BY;
	}

	public static boolean isOver(double seconds, boolean deleted) {
		boolean piecesAreGone = deleted && seconds >= BREAK_ENDS;
		return piecesAreGone || cardTime(seconds) >= LENGTH;
	}

	public static double screenshotAt(boolean deleted) {
		return deleted ? SCREENSHOT_BEFORE_BREAK : SCREENSHOT;
	}

	public static boolean canStillChangeResult(double seconds) {
		return seconds < LATEST_HELMET_RESULT;
	}
}
