package com.dyeluxe.dungeon.roll;

final class RollClock {
	private static final double SECONDS_PER_NANO = 1e-9;
	private static final int WARM_UP_FRAMES = 3;
	private static final double CATCH_UP = .05;
	private static final double LEARNING = .05;
	private static final double LONGEST_STEADY_GAP = 2;

	private int frames;
	private long previousFrameAt;
	private double usualGap;
	private double realTime;
	private volatile double shownTime;

	double nextFrame(long now) {
		double gap = (now - previousFrameAt) * SECONDS_PER_NANO;
		previousFrameAt = now;
		frames++;
		if (frames <= WARM_UP_FRAMES) {
			usualGap = frames == 1 ? 0 : gap;
			return shownTime;
		}
		realTime += gap;
		boolean hitch = gap > LONGEST_STEADY_GAP * usualGap;
		if (hitch) shownTime = Math.max(shownTime, realTime);
		else shownTime += Math.max(0, usualGap + (realTime - shownTime - usualGap) * CATCH_UP);
		usualGap += (Math.min(gap, LONGEST_STEADY_GAP * usualGap) - usualGap) * LEARNING;
		return shownTime;
	}

	boolean running() {
		return frames > WARM_UP_FRAMES;
	}

	double time() {
		return shownTime;
	}
}
