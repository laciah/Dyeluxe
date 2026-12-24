package com.dyeluxe.totem;

public final class TotemCurve {
	static final int TICKS = 40;
	static final float SWAY = 0.3f;
	static final float HALF_VIEW = (float) Math.tan(Math.toRadians(35));
	private static final double[] MINECRAFT_CURVE = {4.0, -13.8, 25.5, -24.95, 10.25};
	private static final float FARTHEST = 10;
	private static final float COMES_CLOSER_BY = 9;
	private static final float SWING_AT_PEAK = 0.44f;
	private static final float HALFWAY = 0.5f;
	private static final int PEAK_SEARCH_STEPS = 40;
	static final float PEAK = findPeak();

	private TotemCurve() {}

	private static float findPeak() {
		float tooEarly = 0;
		float lateEnough = HALFWAY;
		for (int step = 0; step < PEAK_SEARCH_STEPS; step++) {
			float middle = (tooEarly + lateEnough) / 2;
			if (swing(middle) < SWING_AT_PEAK) tooEarly = middle;
			else lateEnough = middle;
		}
		return lateEnough;
	}

	public static double swing(double progress) {
		double swing = 0;
		double power = progress;
		for (double weight : MINECRAFT_CURVE) {
			swing += weight * power;
			power *= progress;
		}
		return swing;
	}

	public static float progress(int ticksLeft, float partial) {
		return (TICKS - ticksLeft + partial) / TICKS;
	}

	static float angle(float progress) {
		return (float) (swing(progress) * Math.PI);
	}

	static float drift(float angle) {
		return Math.abs((float) Math.sin(2 * angle));
	}

	static float depth(double angle) {
		return FARTHEST - COMES_CLOSER_BY * (float) Math.sin(angle);
	}

	static float depthAt(int ticksLeft, float partial) {
		return depth(angle(progress(ticksLeft, partial)));
	}

	static boolean beforePeak(int ticksLeft) {
		return progress(ticksLeft, 0) < PEAK;
	}

	static boolean pastPeak(int ticksLeft, float partial) {
		return TICKS - ticksLeft + partial >= PEAK * TICKS;
	}
}
