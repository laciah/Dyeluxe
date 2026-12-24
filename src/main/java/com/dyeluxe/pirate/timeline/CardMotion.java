package com.dyeluxe.pirate.timeline;

import static com.dyeluxe.render.Easing.easeInOut;
import static com.dyeluxe.render.Easing.progress;
import static com.dyeluxe.render.Easing.sample;

public final class CardMotion {
	public static final int PICTURES = 10;
	private static final double FIRST_PICTURE_AT = 1.1;
	private static final double SECONDS_PER_PICTURE = 1 / 20.0;
	private static final double SECONDS_PER_FRAME = 1 / 60.0;

	public static final double FLY_STARTS_AT = .133;
	public static final double LAND_AT = 1.566;
	private static final double[] FLY_HEIGHTS = {
			317, 298, 269.5, 233, 205, 178.5, 155, 133, 113.5, 96, 80.5, 66.5,
			54, 43.5, 34, 26, 19.5, 13.5, 9, 5.5, 3, 1, 0};
	private static final double[] FLY_SIZES = {
			.37, .548, .67, .751, .782, .812, .838, .863, .883, .898, .919, .929,
			.939, .949, .959, .975, .98, .98, .99, .99, 1, 1, 1};
	private static final double[] LANDED_SIZES = {0, .43, 1.09, 1.5, 1.5, 1.4, 1.3, 1.2, 1.12, 1.05, 1.01, 1};

	private static final TimeSpan SHAKE_BUILDS_UP = new TimeSpan(.5, .55);
	private static final double[] SHAKE_ANGLES = {
			0.06, 2.4, 2.14, 2.92, 3.18, 2.14, -0.46, -1.76, -2.28, -1.76, 1.1, 2.66, 1.1, -1.76, -2.54, -3.06, -2.02,
			0.06, 2.14, 0.58, -0.46, 0.58, 0.32, -2.02, -0.46, 1.62, -0.46, -3.06, -2.02, 0.58, 0.58, -2.54, -3.83, -1.76, 1.62, 3.44,
			5, 2.92, 1.36, 1.1, 1.88, 2.14, 1.62, 0.06, -1.24, -2.28, -0.72, 0.32, 0.06, -0.2, 0.84, 2.14, 0.58, -2.28, -3.57};

	private static final double[] KICK_TIMES = {.65, .8, .95};
	private static final double KICK_LENGTH = .14;
	private static final double KICK_ANGLE = 6;

	private static final TimeSpan CHARGE_UP = new TimeSpan(1.1, 1.45);
	private static final double CHARGE_SPEEDS_UP = 1.8;
	private static final double CHARGE_GROWTH = .25;
	private static final TimeSpan BULGE = new TimeSpan(1.22, 1.45);
	private static final double MOST_BULGE = .09;
	private static final TimeSpan TURN_WHITE = new TimeSpan(1.49, 1.55);
	private static final double MOST_WHITE = .5;

	private CardMotion() {}

	public static double flyY(double time) {
		return sample(time, FLY_STARTS_AT, SECONDS_PER_FRAME, FLY_HEIGHTS);
	}

	public static double flySize(double time) {
		return sample(time, FLY_STARTS_AT, SECONDS_PER_FRAME, FLY_SIZES);
	}

	public static double tokenSize(double time) {
		return sample(time, LAND_AT, SECONDS_PER_FRAME, LANDED_SIZES);
	}

	public static double shake(double time) {
		return SHAKE_BUILDS_UP.progress(time) * sample(time, SHAKE_BUILDS_UP.end(), SECONDS_PER_FRAME, SHAKE_ANGLES);
	}

	public static double kickTilt(double seconds) {
		double tilt = 0;
		double angle = KICK_ANGLE;
		for (double kickTime : KICK_TIMES) {
			tilt += angle * kickStrength(seconds, kickTime);
			angle = -angle;
		}
		return tilt;
	}

	public static double kickPulse(double seconds) {
		double strongest = 0;
		for (double kickTime : KICK_TIMES) strongest = Math.max(strongest, kickStrength(seconds, kickTime));
		return strongest;
	}

	private static double kickStrength(double seconds, double kickTime) {
		double sinceKick = seconds - kickTime;
		if (sinceKick < 0 || sinceKick >= KICK_LENGTH) return 0;
		return Math.pow(1 - sinceKick / KICK_LENGTH, 2);
	}

	public static double charge(double time) {
		return Math.pow(CHARGE_UP.progress(time), CHARGE_SPEEDS_UP);
	}

	public static double growth(double charge) {
		return 1 + CHARGE_GROWTH * charge;
	}

	public static double bulge(double time) {
		return MOST_BULGE * easeInOut(BULGE.progress(time));
	}

	public static double whiteness(double time) {
		return MOST_WHITE * TURN_WHITE.progress(time);
	}

	public static double pictureTime(int picture) {
		return FIRST_PICTURE_AT + picture * SECONDS_PER_PICTURE;
	}

	public static int pictureAt(double time) {
		long picture = Math.round((time - FIRST_PICTURE_AT) / SECONDS_PER_PICTURE);
		return (int) Math.max(0, Math.min(PICTURES - 1, picture));
	}
}
