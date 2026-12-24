package com.dyeluxe.pirate.timeline;

import static com.dyeluxe.render.Easing.progress;
import static com.dyeluxe.render.Easing.sample;

public final class StageMotion {
	private static final double SHRINK_BY = .347;
	public static final double SETTLED_SIZE = 1 - SHRINK_BY;
	private static final double START_HEIGHT = 250;
	private static final double MOVE_UP_BY = 73;
	private static final double SETTLE_STARTS_AT = 5.1;
	private static final double SETTLE_STEP = .1;
	private static final double[] SETTLE = {0, .13, .39, .61, .77, .87, .93, .97, .99, 1};

	private static final double GHOST_BRIGHTNESS = .62;
	private static final double GHOST_IN_STARTS_AT = 1.88;
	private static final double GHOST_IN_STEP = .1;
	private static final double[] GHOST_IN = {0, .2, .45, .62, .78, .9, .95, 1};
	private static final double GHOST_OUT_STARTS_AT = 4.1;
	private static final double GHOST_OUT_STEP = .05;
	private static final double[] GHOST_OUT = {1, .94, .88, .8, .73, .64, .56, .43, .31, .22, .11, .06, .04, .02, 0};

	private static final double FLASH_STARTS_AT = 1.466;
	private static final double FLASH_STEP = 1 / 60.0;
	private static final double FLASH_STRETCH = 1.25;
	private static final double[] FLASH_LENGTH = {145, 221, 273, 309, 334, 349, 353, 370, 370, 371};

	private static final TimeSpan FADE_OUT = new TimeSpan(9.7, PopupClock.LENGTH);

	private StageMotion() {}

	public static double settled(double time) {
		return sample(time, SETTLE_STARTS_AT, SETTLE_STEP, SETTLE);
	}

	public static double size(double settled) {
		return 1 - SHRINK_BY * settled;
	}

	public static double centreY(double settled) {
		return START_HEIGHT - MOVE_UP_BY * settled;
	}

	public static double fade(double time) {
		return 1 - FADE_OUT.progress(time);
	}

	public static double ghostStrength(double ghostTime) {
		double fadedIn = sample(ghostTime, GHOST_IN_STARTS_AT, GHOST_IN_STEP, GHOST_IN);
		double notFadedOut = sample(ghostTime, GHOST_OUT_STARTS_AT, GHOST_OUT_STEP, GHOST_OUT);
		return GHOST_BRIGHTNESS * fadedIn * notFadedOut;
	}

	public static double flashLength(double time) {
		return sample(time, FLASH_STARTS_AT, FLASH_STEP, FLASH_LENGTH) * FLASH_STRETCH;
	}
}
