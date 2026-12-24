package com.dyeluxe.gui.widget;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;

public final class Scrollbar {
	private static final int WIDTH = 2;
	private static final int SMALLEST_BAR = 12;

	private Scrollbar() {}

	public static void draw(Painter draw, int right, int top, int height, int contentHeight, double scrolled) {
		int barHeight = Math.max(draw.pixels(SMALLEST_BAR), height * height / contentHeight);
		drawBar(draw, right, top, height, barHeight, scrolled);
	}

	public static void drawBar(Painter draw, int right, int top, int height, int barHeight, double scrolled) {
		int barTop = top + (int) Math.round((height - barHeight) * scrolled);
		draw.round(right - draw.pixels(WIDTH), barTop, right, barTop + barHeight, draw.pixels(1), Palette.SCROLLBAR);
	}
}
