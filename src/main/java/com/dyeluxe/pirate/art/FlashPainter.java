package com.dyeluxe.pirate.art;

import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

import static com.dyeluxe.pirate.art.Ink.ink;
import static com.dyeluxe.pirate.art.Ink.solid;

public final class FlashPainter {
	public static final double HALF_LENGTH = 464;

	private static final int WIDTH = 940;
	private static final int HEIGHT = 60;
	private static final double MIDDLE_X = 470;
	private static final double MIDDLE_Y = 40;

	private static final double TOP_BULGE = -48;
	private static final double BOTTOM_BULGE = 22;
	private static final double UPPER_EDGE = -8;
	private static final double LOWER_EDGE = -6;

	private static final double BRIGHT_LINE_TOP = -16;
	private static final double BRIGHT_LINE_HEIGHT = 4;

	private static final double PALE_OPACITY = 0.7;
	private static final double PALE_START = 0.3;
	private static final double PALE_END = 0.7;

	private FlashPainter() {}

	static Painting paint(double screen) {
		Canvas canvas = Canvas.scaled(WIDTH, HEIGHT, MIDDLE_X, MIDDLE_Y, Shrinker.OVERSIZE, screen * Shrinker.OVERSIZE);
		canvas.pen.setPaint(Fade.from(ink(Ink.LIGHT, 0))
				.then(PALE_START, ink(Ink.PALE, PALE_OPACITY))
				.then(Fade.HALFWAY, solid(Ink.WHITE))
				.then(PALE_END, ink(Ink.PALE, PALE_OPACITY))
				.to(ink(Ink.LIGHT, 0))
				.sideways(-HALF_LENGTH, HALF_LENGTH));
		canvas.pen.fill(blade());
		canvas.pen.setColor(solid(Ink.WHITE));
		canvas.pen.fill(new Rectangle2D.Double(-HALF_LENGTH / 2, BRIGHT_LINE_TOP, HALF_LENGTH, BRIGHT_LINE_HEIGHT));
		return canvas.painting();
	}

	private static Path2D blade() {
		Path2D blade = new Path2D.Double();
		blade.moveTo(-HALF_LENGTH, UPPER_EDGE);
		blade.quadTo(0, TOP_BULGE, HALF_LENGTH, UPPER_EDGE);
		blade.lineTo(HALF_LENGTH, LOWER_EDGE);
		blade.quadTo(0, BOTTOM_BULGE, -HALF_LENGTH, LOWER_EDGE);
		blade.closePath();
		return blade;
	}
}
