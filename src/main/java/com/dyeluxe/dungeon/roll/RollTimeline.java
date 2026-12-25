package com.dyeluxe.dungeon.roll;

import com.dyeluxe.render.Bezier;
import com.dyeluxe.render.Easing;

final class RollTimeline {
	private static final double OPENED = .25;
	private static final double FULLY_VISIBLE = .1;
	static final double ROLL_STARTS = .1;
	private static final double ROLL_STOPS = 6.1;
	private static final double NAME_FULLY_VISIBLE = 6.25;
	private static final double FADE_STARTS = 7.1;
	static final double END = 7.3;
	static final double WINNER_DECIDED_BY = 2;
	private static final double FAST_START = .82;
	private static final double SLOW_STOP = 1;

	private RollTimeline() {}

	static double openness(double time) {
		return Easing.smoothStep(Easing.progress(time, 0, OPENED));
	}

	static double opacity(double time) {
		double fadedIn = Easing.progress(time, 0, FULLY_VISIBLE);
		double fadedOut = time <= FADE_STARTS ? 0 : Bezier.ease(Easing.progress(time, FADE_STARTS, END));
		return fadedIn * (1 - fadedOut);
	}

	static double nameOpacity(double time) {
		return Easing.progress(time, ROLL_STOPS, NAME_FULLY_VISIBLE) * opacity(time);
	}

	static double distanceRolled(double time) {
		return Bezier.at(Easing.progress(time, ROLL_STARTS, ROLL_STOPS), FAST_START, SLOW_STOP);
	}
}
