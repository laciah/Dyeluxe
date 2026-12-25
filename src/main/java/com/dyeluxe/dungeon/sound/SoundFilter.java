package com.dyeluxe.dungeon.sound;

final class SoundFilter {
	private static final double STEEPNESS = Math.sqrt(2);

	private final double fromNow;
	private final double fromLast;
	private final double lastResult;
	private final double resultBeforeLast;
	private double waiting;
	private double waitingLonger;

	private SoundFilter(double pitch, double samplesPerSecond, boolean keepsHigh) {
		double turn = 2 * Math.PI * pitch / samplesPerSecond;
		double cosine = Math.cos(turn);
		double damping = Math.sin(turn) / STEEPNESS;
		double whole = 1 + damping;
		fromNow = (keepsHigh ? 1 + cosine : 1 - cosine) / 2 / whole;
		fromLast = keepsHigh ? -2 * fromNow : 2 * fromNow;
		lastResult = -2 * cosine / whole;
		resultBeforeLast = (1 - damping) / whole;
	}

	static SoundFilter keepAbove(double pitch, double samplesPerSecond) {
		return new SoundFilter(pitch, samplesPerSecond, true);
	}

	static SoundFilter keepBelow(double pitch, double samplesPerSecond) {
		return new SoundFilter(pitch, samplesPerSecond, false);
	}

	double next(double sample) {
		double result = fromNow * sample + waiting;
		waiting = fromLast * sample - lastResult * result + waitingLonger;
		waitingLonger = fromNow * sample - resultBeforeLast * result;
		return result;
	}
}
