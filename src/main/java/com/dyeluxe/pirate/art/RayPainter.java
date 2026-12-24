package com.dyeluxe.pirate.art;

import java.awt.geom.Path2D;

import static com.dyeluxe.pirate.art.Ink.ink;

public final class RayPainter {
	public static final double LENGTH = 550;
	public static final double HALF_ANGLE = .13;
	private static final double MARGIN = 4;
	private static final int TIP_STEPS = 16;
	private static final double MIDDLE_PLACE = 0.4;
	private static final double START_OPACITY = 0.34;
	private static final double MIDDLE_OPACITY = 0.14;

	private RayPainter() {}

	static Painting paint(double screen) {
		double halfHeight = LENGTH * Math.sin(HALF_ANGLE) + MARGIN;
		int width = (int) Math.ceil((LENGTH + 2 * MARGIN) * screen);
		int height = (int) Math.ceil(2 * halfHeight * screen);
		Canvas canvas = new Canvas(width, height, (float) (MARGIN * screen), height / 2f, screen, screen);
		canvas.pen.setPaint(Fade.from(ink(Ink.PALE, START_OPACITY))
				.then(MIDDLE_PLACE, ink(Ink.LIGHT, MIDDLE_OPACITY))
				.to(ink(Ink.LIGHT, 0))
				.outward(0, 0, LENGTH));
		canvas.pen.fill(beam());
		return canvas.painting();
	}

	private static Path2D beam() {
		Path2D beam = new Path2D.Double();
		beam.moveTo(0, 0);
		for (int step = 0; step <= TIP_STEPS; step++) {
			double angle = -HALF_ANGLE + 2 * HALF_ANGLE * step / TIP_STEPS;
			beam.lineTo(LENGTH * Math.cos(angle), LENGTH * Math.sin(angle));
		}
		beam.closePath();
		return beam;
	}
}
