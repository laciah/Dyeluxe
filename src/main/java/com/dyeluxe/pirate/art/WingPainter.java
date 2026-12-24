package com.dyeluxe.pirate.art;

import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Shape;

import static com.dyeluxe.pirate.art.Ink.ink;
import static com.dyeluxe.pirate.art.Ink.solid;
import static com.dyeluxe.pirate.art.Point.at;
import static com.dyeluxe.render.ColourMix.mix;

final class WingPainter {
	private static final int WIDTH = 320;
	private static final int HEIGHT = 300;
	private static final double SLANT = -0.25;

	private static final Point[] BOLT = {
			at(64, -106), at(46, -52), at(66, -48), at(32, 26), at(52, 28), at(4, 102),
			at(20, 38), at(0, 36), at(36, -42), at(18, -46), at(42, -102)};
	private static final Point[] SEVEN = {at(-78, -92), at(56, -92), at(-14, 104), at(-40, 104), at(22, -68), at(-70, -68)};
	private static final Point[] SPIKE = {at(-70, -92), at(-106, -120), at(-82, -86), at(-98, -72), at(-62, -70)};
	private static final Point[] BARB = {at(-46, 8), at(-30, -10), at(-30, 26)};

	private static final Point LIGHT_SIDE = at(-60, -100);
	private static final Point DARK_SIDE = at(40, 100);
	private static final double LIGHT_SIDE_WHITENESS = 0.35;
	private static final double DARK_SIDE_DARKNESS = 0.12;
	private static final double SHINE_WIDTH = 9;
	private static final double SHINE_START = 0.7;
	private static final double SHINE_END = 0.15;
	private static final double OUTLINE_WIDTH = 7;
	private static final double OUTLINE_DARKNESS = 0.5;

	private WingPainter() {}

	static Painting paint(double scale) {
		Canvas canvas = Canvas.scaled(WIDTH, HEIGHT, WIDTH / 2.0, HEIGHT / 2.0, scale, scale);
		Graphics2D pen = canvas.pen;
		pen.shear(SLANT, 0);
		paintPlate(pen, Outline.of(BOLT));
		paintPlate(pen, Outline.of(SEVEN));
		paintPlate(pen, Outline.of(SPIKE));
		pen.setColor(solid(Ink.PALE));
		pen.fill(Outline.of(BARB));
		return canvas.painting();
	}

	private static void paintPlate(Graphics2D pen, Shape plate) {
		pen.setPaint(lightToDark(Fade.from(solid(mix(Ink.PALE, Ink.WHITE, LIGHT_SIDE_WHITENESS)))
				.then(Fade.HALFWAY, solid(Ink.LIGHT))
				.to(solid(mix(Ink.DYE, Ink.BLACK, DARK_SIDE_DARKNESS)))));
		pen.fill(plate);

		Shape everything = pen.getClip();
		pen.clip(plate);
		pen.setStroke(Pens.border(SHINE_WIDTH));
		pen.setPaint(lightToDark(Fade.from(ink(Ink.WHITE, SHINE_START)).to(ink(Ink.WHITE, SHINE_END))));
		pen.draw(plate);
		pen.setClip(everything);

		pen.setStroke(Pens.border(OUTLINE_WIDTH));
		pen.setColor(solid(mix(Ink.DYE, Ink.BLACK, OUTLINE_DARKNESS)));
		pen.draw(plate);
	}

	private static Paint lightToDark(Fade fade) {
		return fade.line(LIGHT_SIDE.across(), LIGHT_SIDE.down(), DARK_SIDE.across(), DARK_SIDE.down());
	}
}
