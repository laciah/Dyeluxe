package com.dyeluxe.gui.draw;

public final class PixelIcons {
	private static final int ARROW_WIDTH = 7;
	private static final int ARROW_HEIGHT = 4;
	private static final int COLOUR_SQUARE = 8;
	private static final int BLACK = 0xFF000000;
	private static final int BACK_ICON_LEFT = 6;
	private static final int BACK_ICON_TOP = 4;

	private static final String[] TICK = {
			"......#",
			".....#.",
			"#...#..",
			".#.#...",
			"..#....",
	};
	private static final String[] BACK = {
			"...#",
			"..#.",
			".#..",
			"#...",
			"#...",
			".#..",
			"..#.",
			"...#",
	};

	private PixelIcons() {}

	public static void arrow(Painter draw, int iconLeft, int iconTop, boolean up, int colour) {
		for (int step = 0; step < ARROW_HEIGHT; step++) {
			int row = up ? ARROW_HEIGHT - 1 - step : step;
			int left = iconLeft + draw.pixels(step);
			int right = iconLeft + draw.pixels(ARROW_WIDTH - step);
			draw.fill(left, iconTop + draw.pixels(row), right, iconTop + draw.pixels(row + 1), colour);
		}
	}

	public static void tick(Painter draw, int iconLeft, int iconTop, int colour) {
		picture(draw, TICK, iconLeft, iconTop, 0, 0, colour);
	}

	public static void back(Painter draw, int iconLeft, int iconTop, int colour) {
		picture(draw, BACK, iconLeft, iconTop, BACK_ICON_LEFT, BACK_ICON_TOP, colour);
	}

	public static void colourSquare(Painter draw, int iconLeft, int iconTop, int rgb) {
		int size = draw.pixels(COLOUR_SQUARE);
		draw.framed(iconLeft, iconTop, iconLeft + size, iconTop + size, draw.pixels(1), Palette.SQUARE_EDGE, BLACK | rgb);
	}

	private static void picture(Painter draw, String[] rows, int iconLeft, int iconTop, int firstColumn, int firstRow, int colour) {
		for (int row = 0; row < rows.length; row++) {
			for (int column = 0; column < rows[row].length(); column++) {
				if (rows[row].charAt(column) == '#') pixel(draw, iconLeft, iconTop, firstColumn + column, firstRow + row, colour);
			}
		}
	}

	private static void pixel(Painter draw, int iconLeft, int iconTop, int column, int row, int colour) {
		int left = iconLeft + draw.pixels(column);
		int top = iconTop + draw.pixels(row);
		draw.fill(left, top, iconLeft + draw.pixels(column + 1), iconTop + draw.pixels(row + 1), colour);
	}
}
