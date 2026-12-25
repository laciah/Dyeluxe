package com.dyeluxe.pirate.timeline;

import static com.dyeluxe.render.Easing.sample;

public final class RingMotion {
	private static final double START = 1.516;
	private static final double SECONDS_PER_FRAME = 1 / 60.0;

	private static final double[] OUTER = {
			0, 60, 75, 110, 150, 190, 240, 300, 405, 452, 491, 530, 567,
			597, 624, 637, 660, 685, 700, 718, 740, 757, 773, 790, 805, 818, 830};
	private static final double[] INNER = {
			0, 0, 0, 40, 100, 150, 190, 215, 230, 328, 390, 440, 481,
			515, 551, 571, 598, 620, 644, 667, 690, 707, 723, 740, 755, 768, 780};
	private static final double[] STRENGTH = {
			1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
			1, 1, 1, 1, .9, .8, .75, .55, .5, .45, .35, .2, .1, 0};

	private RingMotion() {}

	public static double outer(double time) {
		return sample(time, START, SECONDS_PER_FRAME, OUTER);
	}

	public static double inner(double time) {
		return sample(time, START, SECONDS_PER_FRAME, INNER);
	}

	public static double strength(double time) {
		return sample(time, START, SECONDS_PER_FRAME, STRENGTH);
	}
}
