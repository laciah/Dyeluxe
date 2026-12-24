package com.dyeluxe.render;

import net.minecraft.util.ARGB;

public final class ColourMix {
	private ColourMix() {}

	public static int mix(int from, int to, double amount) {
		return ARGB.color(
				between(ARGB.alpha(from), ARGB.alpha(to), amount),
				between(ARGB.red(from), ARGB.red(to), amount),
				between(ARGB.green(from), ARGB.green(to), amount),
				between(ARGB.blue(from), ARGB.blue(to), amount));
	}

	private static int between(int from, int to, double amount) {
		return (int) Math.round(from + (to - from) * amount);
	}
}
