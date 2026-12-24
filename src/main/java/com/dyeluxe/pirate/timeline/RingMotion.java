package com.dyeluxe.pirate.timeline;

import static com.dyeluxe.render.Easing.sample;

public final class RingMotion {
	public static final int PICTURES = 13;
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

	public static int frameOf(int picture) {
		return 1 + 2 * picture;
	}

	public static double timeOf(int frame) {
		return START + frame * SECONDS_PER_FRAME;
	}

	public static double outer(int frame) {
		return OUTER[frame];
	}

	public static double inner(int frame) {
		return INNER[frame];
	}

	public static double strength(int frame) {
		return STRENGTH[frame];
	}

	public static int pictureAt(double time) {
		double frame = (time - START) / SECONDS_PER_FRAME;
		return (int) Math.max(0, Math.min(PICTURES - 1, Math.round((frame - 1) / 2)));
	}

	public static double sizeAt(double time, int picture) {
		return sample(time, START, SECONDS_PER_FRAME, OUTER) / OUTER[frameOf(picture)];
	}

	public static double strengthAt(double time, int picture) {
		return Math.min(1, sample(time, START, SECONDS_PER_FRAME, STRENGTH) / STRENGTH[frameOf(picture)]);
	}
}
