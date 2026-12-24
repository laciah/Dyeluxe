package com.dyeluxe.pirate.art;

import com.dyeluxe.render.Easing;
import net.minecraft.util.ARGB;

import java.awt.Color;

import static com.dyeluxe.render.ColourMix.mix;

final class Ink {
	static final int DYE = 0xFF0000;
	static final int WHITE = 0x00FF00;
	static final int BLACK = 0;

	private static final double LIGHT_WHITENESS = 0.45;
	private static final double PALE_WHITENESS = 0.7;
	static final int LIGHT = mix(DYE, WHITE, LIGHT_WHITENESS);
	static final int PALE = mix(DYE, WHITE, PALE_WHITENESS);

	private static final int SOLID = 255;

	private Ink() {}

	static Color solid(int ink) {
		return ink(ink, 1);
	}

	static Color ink(int ink, double opacity) {
		int alpha = (int) Math.round(Easing.clamp(opacity) * SOLID);
		return new Color(ARGB.red(ink), ARGB.green(ink), ARGB.blue(ink), alpha);
	}
}
