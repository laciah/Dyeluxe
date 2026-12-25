package com.dyeluxe.dungeon.roll;

enum TileSize {
	STRIP(320, 224, 718, 160), LENS(360, 270, 360, 192);

	private static final int GAP = 20;
	private static final double ITEM_RISE = .04;
	private static final int ITEM_PIXELS = 16;
	private static final int SHARP_DETAIL = 2;
	private static final int BLURRY_DETAIL = 4;

	private final int width;
	private final int height;
	private final int reach;
	private final int itemSize;

	TileSize(int width, int height, int reach, int itemSize) {
		this.width = width;
		this.height = height;
		this.reach = reach;
		this.itemSize = itemSize;
	}

	TileBox onScreen(double scale) {
		return new TileBox(evenPixels(width, scale), evenPixels(height, scale), pixels(GAP, scale),
				pixels(reach, scale), ITEM_PIXELS * Math.max(1, pixels(itemSize, scale / ITEM_PIXELS)), pixels(height * ITEM_RISE, scale));
	}

	int pictureSize(TileBox box) {
		return this == LENS ? SHARP_DETAIL * box.itemSize() : BLURRY_DETAIL * ITEM_PIXELS;
	}

	private static int pixels(double length, double scale) {
		return (int) Math.round(length * scale);
	}

	private static int evenPixels(double length, double scale) {
		return 2 * Math.max(1, pixels(length / 2, scale));
	}
}
