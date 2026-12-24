package com.dyeluxe.pirate.art;

import com.dyeluxe.pirate.timeline.CardMotion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.concurrent.Semaphore;

import static com.dyeluxe.pirate.art.Ink.ink;
import static com.dyeluxe.pirate.art.Ink.solid;
import static com.dyeluxe.pirate.art.Point.at;
import static com.dyeluxe.render.ColourMix.mix;

final class CardPainter {
	static final Point[] FRAME = {at(-98, -92), at(96, -74), at(85, 70), at(-89, 90)};

	private static final Point[] SMALL_FACE = {at(-64, -64), at(64, -43), at(69, 52), at(-65, 58)};
	private static final double FACE_SIZE = 1.22;
	private static final Point[] FACE = Outline.scaled(SMALL_FACE, FACE_SIZE);
	private static final Point MIDDLE = Outline.centre(FACE);
	private static final Point TOP_LEFT = FACE[0];
	private static final Point BOTTOM_RIGHT = FACE[2];

	private static final int PICTURE_SIZE = 240;
	private static final int CARDS_AT_ONCE = 2;
	private static final Semaphore CARD_SLOTS = new Semaphore(CARDS_AT_ONCE);

	private static final double RIM_WIDTH = 10;
	private static final double LIT_RIM_WIDTH = 3;
	private static final double RIM_DARKNESS = 0.55;
	private static final double LIT_RIM_LIGHTNESS = 0.6;

	private static final double FACE_FADE_CORNER = 75;
	private static final double FACE_FADE_MIDDLE = 0.45;
	private static final double CORNER_LIGHTNESS = 0.38;
	private static final double CORNER_DARKNESS = 0.38;
	private static final double CHARGE_LIGHTENS_CORNER = 0.5;
	private static final double CHARGE_LIGHTENS_FACE = 0.55;

	private static final double EDGE_WIDTH = 16;
	private static final double EDGE_FADE_CORNER = 70;
	private static final double EDGE_LIGHT = 0.6;
	private static final int EDGE_SHADOW_ALPHA = 110;
	private static final Color EDGE_SHADOW = new Color(0, 0, 0, EDGE_SHADOW_ALPHA);
	private static final double INNER_LINE_WIDTH = 1.6;
	private static final double INNER_LINE_SIZE = 0.86;
	private static final double INNER_LINE_OPACITY = 0.75;

	private static final double SHINE_OPACITY = 0.38;
	private static final double SHINE_STARTS_ABOVE = 80;
	private static final double SHINE_ENDS_BELOW = 5;
	private static final double SHINE_LEFT = 150;
	private static final double SHINE_TOP = 205;
	private static final double SHINE_WIDTH = 300;
	private static final double SHINE_HEIGHT = 215;

	private static final double GLOW_RADIUS = 95;
	private static final double GLOW_MIDDLE = 0.45;
	private static final double GLOW_CENTRE_OPACITY = 0.95;
	private static final double GLOW_MIDDLE_OPACITY = 0.8;

	private static final double GLINT_OPACITY = 0.55;
	private static final double GLINT_START = 0.08;
	private static final double GLINT_WIDEST_AT = 0.42;
	private static final double GLINT_WIDTH = 0.07;
	private static final double GLINT_END = GLINT_WIDEST_AT + 0.05;

	private final double charge;
	private final double bulge;
	private final double whiteness;
	private final double growth;
	private final double scale;
	private final Shape face;

	private CardPainter(double charge, double bulge, double whiteness, double scale) {
		this.charge = charge;
		this.bulge = bulge;
		this.whiteness = whiteness;
		this.scale = scale;
		growth = CardMotion.growth(charge);
		face = Outline.bulging(FACE, bulge);
	}

	static Painting flying(int picture, double screen) {
		double time = CardMotion.pictureTime(picture);
		double charge = CardMotion.charge(time);
		double scale = screen * CardMotion.growth(charge) * Shrinker.OVERSIZE;
		CARD_SLOTS.acquireUninterruptibly();
		try {
			CardPainter painter = new CardPainter(charge, CardMotion.bulge(time), CardMotion.whiteness(time), scale);
			return Shrinker.toAnySize(painter.paint());
		} finally {
			CARD_SLOTS.release();
		}
	}

	static Painting resting(double scale) {
		return new CardPainter(0, 0, 0, scale).paint();
	}

	private Painting paint() {
		Canvas card = canvas();
		paintFrame(card.pen);
		paintFace(card.pen);
		Overlay.draw(card.image(), gloss(), faceMask());
		return card.painting();
	}

	private Canvas canvas() {
		int pixels = (int) Math.ceil(PICTURE_SIZE * scale);
		return new Canvas(pixels, pixels, pixels / 2.0, pixels / 2.0, scale, scale);
	}

	private void paintFrame(Graphics2D pen) {
		Shape frame = Outline.bulging(FRAME, bulge);
		double glow = Math.max(charge, whiteness);
		int rim = mix(Ink.DYE, Ink.BLACK, RIM_DARKNESS);
		int litRim = mix(Ink.DYE, Ink.WHITE, LIT_RIM_LIGHTNESS);
		pen.setStroke(border(RIM_WIDTH));
		pen.setColor(solid(mix(rim, Ink.WHITE, glow)));
		pen.draw(frame);
		pen.setStroke(border(LIT_RIM_WIDTH));
		pen.setColor(solid(mix(litRim, Ink.WHITE, glow)));
		pen.draw(frame);
	}

	private void paintFace(Graphics2D pen) {
		int lightCorner = mix(Ink.DYE, Ink.WHITE, CORNER_LIGHTNESS + CHARGE_LIGHTENS_CORNER * charge);
		int middle = mix(Ink.DYE, Ink.WHITE, CHARGE_LIGHTENS_FACE * charge);
		int darkCorner = mix(mix(Ink.DYE, Ink.BLACK, CORNER_DARKNESS), Ink.WHITE, CHARGE_LIGHTENS_FACE * charge);
		pen.setPaint(Fade.from(solid(lightCorner))
				.then(FACE_FADE_MIDDLE, solid(middle))
				.to(solid(darkCorner))
				.line(-FACE_FADE_CORNER, -FACE_FADE_CORNER, FACE_FADE_CORNER, FACE_FADE_CORNER));
		pen.fill(face);
	}

	private BufferedImage faceMask() {
		Canvas mask = canvas();
		mask.pen.setColor(Color.WHITE);
		mask.pen.fill(face);
		return mask.image();
	}

	private BufferedImage gloss() {
		Canvas gloss = canvas();
		paintEdges(gloss.pen);
		paintShine(gloss.pen);
		if (charge > 0) paintChargeGlow(gloss.pen);
		paintCornerGlints(gloss.pen);
		if (whiteness > 0) {
			gloss.pen.setColor(ink(Ink.WHITE, whiteness));
			gloss.pen.fill(face);
		}
		return gloss.image();
	}

	private void paintEdges(Graphics2D pen) {
		pen.setStroke(border(EDGE_WIDTH));
		pen.setPaint(Fade.from(ink(Ink.WHITE, EDGE_LIGHT))
				.then(Fade.HALFWAY, ink(Ink.WHITE, 0))
				.to(EDGE_SHADOW)
				.line(-EDGE_FADE_CORNER, -EDGE_FADE_CORNER, EDGE_FADE_CORNER, EDGE_FADE_CORNER));
		pen.draw(face);
		pen.setStroke(new BasicStroke((float) (INNER_LINE_WIDTH / growth)));
		pen.setColor(ink(Ink.PALE, INNER_LINE_OPACITY));
		pen.draw(Outline.bulging(Outline.shrunkToCentre(FACE, INNER_LINE_SIZE), bulge));
	}

	private static void paintShine(Graphics2D pen) {
		pen.setPaint(Fade.from(ink(Ink.WHITE, SHINE_OPACITY))
				.to(ink(Ink.WHITE, 0))
				.down(MIDDLE.down() - SHINE_STARTS_ABOVE, MIDDLE.down() + SHINE_ENDS_BELOW));
		pen.fill(new Ellipse2D.Double(MIDDLE.across() - SHINE_LEFT, MIDDLE.down() - SHINE_TOP, SHINE_WIDTH, SHINE_HEIGHT));
	}

	private void paintChargeGlow(Graphics2D pen) {
		pen.setPaint(Fade.from(ink(Ink.WHITE, GLOW_CENTRE_OPACITY * charge))
				.then(GLOW_MIDDLE, ink(Ink.PALE, GLOW_MIDDLE_OPACITY * charge))
				.to(ink(Ink.LIGHT, 0))
				.outward(0, 0, GLOW_RADIUS));
		pen.fill(new Rectangle2D.Double(-GLOW_RADIUS, -GLOW_RADIUS, 2 * GLOW_RADIUS, 2 * GLOW_RADIUS));
	}

	private static void paintCornerGlints(Graphics2D pen) {
		pen.setColor(ink(Ink.WHITE, GLINT_OPACITY));
		paintCornerGlint(pen, TOP_LEFT);
		paintCornerGlint(pen, BOTTOM_RIGHT);
	}

	private static void paintCornerGlint(Graphics2D pen, Point corner) {
		double sidewaysX = (MIDDLE.down() - corner.down()) * GLINT_WIDTH;
		double sidewaysY = -(MIDDLE.across() - corner.across()) * GLINT_WIDTH;
		Point widest = corner.movedTowards(MIDDLE, GLINT_WIDEST_AT);
		pen.fill(Outline.of(
				corner.movedTowards(MIDDLE, GLINT_START),
				at(widest.across() + sidewaysX, widest.down() + sidewaysY),
				corner.movedTowards(MIDDLE, GLINT_END)));
	}

	private BasicStroke border(double width) {
		return Pens.border(width / growth);
	}
}
