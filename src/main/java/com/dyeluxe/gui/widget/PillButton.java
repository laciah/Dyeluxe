package com.dyeluxe.gui.widget;

import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.render.ColourMix;

public final class PillButton {
	private static final int HEIGHT = 16;
	private static final int SIDE_PADDING = 10;
	private static final int TEXT_TOP = 4;

	private final Painter draw;

	public PillButton(Painter draw) {
		this.draw = draw;
	}

	public static int colour(double rowGlow) {
		return ColourMix.mix(Palette.PILL, Palette.PILL_ON_HOVERED_ROW, rowGlow);
	}

	public int width(Label text) {
		return draw.width(text) + draw.pixels(2 * SIDE_PADDING);
	}

	public void draw(Label text, int left, int top, double rowGlow) {
		int right = left + width(text);
		int bottom = top + draw.pixels(HEIGHT);
		draw.round(left, top, right, bottom, (bottom - top) / 2.0, colour(rowGlow));
		draw.text(text, left + draw.pixels(SIDE_PADDING), top + draw.pixels(TEXT_TOP), Palette.NAME, true);
	}
}
