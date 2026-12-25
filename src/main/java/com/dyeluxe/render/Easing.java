package com.dyeluxe.render;

public final class Easing {
	private Easing() {}

	public static double clamp(double value) {
		return Math.max(0, Math.min(1, value));
	}

	public static double progress(double time, double start, double end) {
		return clamp((time - start) / (end - start));
	}

	public static double easeOut(double progress) {
		return 1 - cubed(1 - progress);
	}

	public static double easeInOut(double progress) {
		boolean firstHalf = progress < .5;
		return firstHalf ? cubed(2 * progress) / 2 : 1 - cubed(2 * (1 - progress)) / 2;
	}

	private static double cubed(double value) {
		return value * value * value;
	}

	public static double smoothStep(double progress) {
		double slowStart = progress * progress;
		double slowStop = 1 - (1 - progress) * (1 - progress);
		return slowStart + (slowStop - slowStart) * progress;
	}

	public static double follow(double seconds, double speed) {
		return 1 - Math.exp(-seconds * speed);
	}

	public static double sample(double time, double start, double secondsPerValue, double[] values) {
		double position = Math.max(0, Math.min(values.length - 1, (time - start) / secondsPerValue));
		int before = (int) Math.floor(position);
		int after = Math.min(values.length - 1, before + 1);
		double howFarBetween = position - before;
		return values[before] + (values[after] - values[before]) * howFarBetween;
	}
}
