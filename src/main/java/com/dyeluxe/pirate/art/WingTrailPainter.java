package com.dyeluxe.pirate.art;

import static com.dyeluxe.pirate.art.Ink.ink;
import static com.dyeluxe.pirate.art.Ink.solid;
import static com.dyeluxe.pirate.art.Point.at;
import static com.dyeluxe.render.ColourMix.mix;

public final class WingTrailPainter {
	private static final double SLANT_START = 18;
	private static final double SLANT = 0.38;
	private static final double STREAK_MIDDLE_Y = -10;
	public static final double STREAK_START = slant(STREAK_MIDDLE_Y);

	private static final int BLOCK_PICTURE_WIDTH = 220;
	private static final int BLOCK_PICTURE_HEIGHT = 110;
	private static final int BLOCK_LEFT = 10;
	private static final int BLOCK_MIDDLE = 55;
	private static final double BLOCK_TOP = -48;
	private static final double BLOCK_BOTTOM = 49;
	private static final double BLOCK_WIDTH = 160;
	private static final double BLOCK_FADE_START = 40;
	private static final double BLOCK_FADE_END = 115;
	private static final double BLOCK_HALF_FADED = 0.6;
	private static final double BLOCK_DARKNESS = 0.25;

	private static final int STREAK_PICTURE_WIDTH = 420;
	private static final int STREAK_PICTURE_HEIGHT = 50;
	private static final int STREAK_MIDDLE = 35;
	private static final double STREAK_LENGTH = 380;
	private static final double STREAK_TOP = -31;
	private static final double STREAK_BOTTOM = 12;
	private static final double STREAK_TIP_TOP = -12;
	private static final double STREAK_TIP_BOTTOM = -9;
	private static final double STREAK_OPACITY = 0.95;
	private static final double STREAK_HALF_FADED = 0.55;
	private static final double PALE_PLACE = 0.25;
	private static final double LIGHT_PLACE = 0.6;

	private static final double SHINE_LENGTH = STREAK_LENGTH * 0.7;
	private static final double SHINE_OPACITY = 0.9;
	private static final double SHINE_BOTTOM = -26;
	private static final double SHINE_TIP_TOP = -19;
	private static final double SHINE_TIP_BOTTOM = -17;

	private WingTrailPainter() {}

	private static double slant(double down) {
		return SLANT_START - SLANT * down;
	}

	private static Point onSlant(double down) {
		return at(slant(down), down);
	}

	static Painting paintBlock(double scale) {
		Canvas canvas = Canvas.scaled(BLOCK_PICTURE_WIDTH, BLOCK_PICTURE_HEIGHT, BLOCK_LEFT, BLOCK_MIDDLE, scale, scale);
		int dark = mix(Ink.DYE, Ink.BLACK, BLOCK_DARKNESS);
		double left = slant(0);
		canvas.pen.setPaint(Fade.from(solid(dark))
				.then(Fade.HALFWAY, ink(dark, BLOCK_HALF_FADED))
				.to(ink(dark, 0))
				.sideways(left + BLOCK_FADE_START, left + BLOCK_FADE_END));
		canvas.pen.fill(Outline.of(
				onSlant(BLOCK_TOP),
				at(slant(BLOCK_TOP) + BLOCK_WIDTH, BLOCK_TOP),
				at(slant(BLOCK_BOTTOM) + BLOCK_WIDTH, BLOCK_BOTTOM),
				onSlant(BLOCK_BOTTOM)));
		return canvas.painting();
	}

	static Painting paintStreak(double scale) {
		Canvas canvas = Canvas.scaled(STREAK_PICTURE_WIDTH, STREAK_PICTURE_HEIGHT, 0, STREAK_MIDDLE, scale, scale);
		double tip = STREAK_START + STREAK_LENGTH;
		canvas.pen.setPaint(Fade.from(ink(Ink.WHITE, STREAK_OPACITY))
				.then(PALE_PLACE, ink(Ink.PALE, STREAK_OPACITY))
				.then(LIGHT_PLACE, ink(Ink.LIGHT, STREAK_HALF_FADED))
				.to(ink(Ink.LIGHT, 0))
				.sideways(STREAK_START, tip));
		canvas.pen.fill(Outline.of(
				onSlant(STREAK_TOP), at(tip, STREAK_TIP_TOP), at(tip, STREAK_TIP_BOTTOM), onSlant(STREAK_BOTTOM)));

		double shineTip = STREAK_START + SHINE_LENGTH;
		canvas.pen.setPaint(Fade.from(ink(Ink.WHITE, SHINE_OPACITY))
				.to(ink(Ink.WHITE, 0))
				.sideways(STREAK_START, shineTip));
		canvas.pen.fill(Outline.of(
				onSlant(STREAK_TOP), at(shineTip, SHINE_TIP_TOP), at(shineTip, SHINE_TIP_BOTTOM), onSlant(SHINE_BOTTOM)));
		return canvas.painting();
	}
}
