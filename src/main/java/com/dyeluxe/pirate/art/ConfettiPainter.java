package com.dyeluxe.pirate.art;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static com.dyeluxe.pirate.art.Point.at;

final class ConfettiPainter {
	private static final int SIZE = 64;
	private static final float DRAWN_AT = 0.5f;

	private ConfettiPainter() {}

	static Painting paint() {
		BufferedImage image = Raster.blank(SIZE, SIZE);
		Graphics2D pen = Raster.pen(image);
		pen.setColor(Ink.solid(Ink.DYE));
		pen.fill(Outline.of(at(SIZE / 2.0, 0), at(SIZE, SIZE), at(0, SIZE)));
		pen.dispose();
		return new Painting(image, SIZE / 2f, SIZE / 2f, DRAWN_AT, DRAWN_AT, true);
	}
}
