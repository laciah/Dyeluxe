package com.dyeluxe.dungeon.roll;

import net.minecraft.util.ARGB;

final class RainbowSlide {
	private static final double RAINBOWS_PER_SECOND = .3;
	private static final int STEPS = 256;

	private RainbowSlide() {}

	static int asColour(double time) {
		double slid = time * RAINBOWS_PER_SECOND;
		int fineSteps = (int) ((slid - Math.floor(slid)) * STEPS * STEPS);
		return ARGB.color(fineSteps / STEPS, fineSteps % STEPS, 0);
	}
}
