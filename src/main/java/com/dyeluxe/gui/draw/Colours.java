package com.dyeluxe.gui.draw;

import com.dyeluxe.render.ColourMix;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;

public final class Colours {
	private static final int BLACK = 0xFF000000;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int FULL = 255;
	private static final double BRIGHT_TONE = 0.35;
	private static final double KNOB_CONTRAST = 3;
	private static final double TITLE_LEAST_CONTRAST = 5.5;
	private static final double TITLE_MOST_CONTRAST = 9.5;
	private static final double TITLE_GAP = 1.5;
	private static final int KNOB_STEPS = 100;
	private static final int TITLE_STEPS = 200;
	private static final double DARK_SCREEN_VALUE = 0.04045;
	private static final double DARK_DIVIDER = 12.92;
	private static final double CURVE_OFFSET = 0.055;
	private static final double CURVE_POWER = 2.4;

	private static final double RED_BRIGHTNESS = 0.2126;
	private static final double GREEN_BRIGHTNESS = 0.7152;
	private static final double BLUE_BRIGHTNESS = 0.0722;
	private static final double SCREEN_GLARE = 0.05;

	private Colours() {}

	static int[] tones(int rgb) {
		int normal = BLACK | rgb;
		return new int[] {normal, ColourMix.mix(normal, WHITE, BRIGHT_TONE)};
	}

	static int deeper(int original) {
		int colour = original;
		for (int step = 1; step <= KNOB_STEPS && contrast(Palette.KNOB_ON, colour) < KNOB_CONTRAST; step++) {
			colour = ColourMix.mix(original, BLACK, step / (double) KNOB_STEPS);
		}
		return colour;
	}

	static int titleShade(int colour) {
		double lineContrast = contrast(colour, Palette.BACKGROUND);
		boolean goDarker = lineContrast >= TITLE_LEAST_CONTRAST * TITLE_GAP;
		return goDarker
				? darkerTitle(colour, Math.min(TITLE_MOST_CONTRAST, lineContrast / TITLE_GAP))
				: lighterTitle(colour, Math.max(TITLE_LEAST_CONTRAST, lineContrast * TITLE_GAP));
	}

	private static int darkerTitle(int original, double wantedContrast) {
		int colour = original;
		for (int step = 1; step <= TITLE_STEPS && contrast(colour, Palette.BACKGROUND) > wantedContrast; step++) {
			colour = ColourMix.mix(original, BLACK, step / (double) TITLE_STEPS);
		}
		return colour;
	}

	private static int lighterTitle(int original, double wantedContrast) {
		int colour = original;
		for (int step = 1; step <= TITLE_STEPS && contrast(colour, Palette.BACKGROUND) < wantedContrast; step++) {
			colour = ColourMix.mix(original, WHITE, step / (double) TITLE_STEPS);
		}
		return colour;
	}

	static double contrast(int firstColour, int secondColour) {
		double first = brightness(firstColour) + SCREEN_GLARE;
		double second = brightness(secondColour) + SCREEN_GLARE;
		return Math.max(first, second) / Math.min(first, second);
	}

	private static double brightness(int colour) {
		return RED_BRIGHTNESS * lightOf(ARGB.red(colour))
				+ GREEN_BRIGHTNESS * lightOf(ARGB.green(colour))
				+ BLUE_BRIGHTNESS * lightOf(ARGB.blue(colour));
	}

	private static double lightOf(int channel) {
		double screenValue = channel / (double) FULL;
		boolean veryDark = screenValue <= DARK_SCREEN_VALUE;
		if (veryDark) return screenValue / DARK_DIVIDER;
		return Math.pow((screenValue + CURVE_OFFSET) / (1 + CURVE_OFFSET), CURVE_POWER);
	}

	public static MutableComponent tinted(String text, int rgb) {
		return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
	}
}
