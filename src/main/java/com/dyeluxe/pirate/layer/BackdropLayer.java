package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.art.GlowPainter;
import com.dyeluxe.pirate.art.RayPainter;
import com.dyeluxe.pirate.art.StillPicture;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.Easing.easeOut;
import static com.dyeluxe.render.Easing.progress;

final class BackdropLayer {
	private static final TimeSpan RAYS_FADE_IN = new TimeSpan(1.7, 1.9);
	private static final TimeSpan RAYS_FADE_OUT = new TimeSpan(4.1, 4.7);
	private static final int RAYS = 7;
	private static final int MIDDLE_RAY = RAYS / 2;
	private static final double STRAIGHT_UP = -Math.PI / 2;
	private static final double ANGLE_BETWEEN_RAYS = .17;
	private static final double RAY_GLOW_SIZE = 520;
	private static final double RAY_GLOW_STRENGTH = .45;
	private static final double SWAY = 0.03;
	private static final double SWAY_SPEED = 1.1;
	private static final double SWAY_DELAY_PER_RAY = 1.7;
	private static final double RAY_LENGTH = 430;
	private static final double RAY_LENGTH_CHANGE = 90;
	private static final double LENGTH_STEP_PER_RAY = 2.3;
	private static final double THINNEST_RAY = 0.035;
	private static final double WIDER_EACH_STEP = 0.02;
	private static final int RAY_WIDTHS = 3;

	private static final TimeSpan BAND_FADES_IN = new TimeSpan(1.7, 2.1);
	private static final double BAND_STRENGTH = .5;
	private static final int BAND_Y = 188;
	private static final double BAND_WIDTH = 1640;
	private static final double BAND_HEIGHT = 152;

	private static final TimeSpan TITLE_GLOW_FADES_IN = new TimeSpan(1.75, 2.1);
	private static final double TITLE_GLOW_STRENGTH = .5;
	private static final int TITLE_GLOW_Y = 185;
	private static final double TITLE_GLOW_WIDTH = 760;
	private static final double TITLE_GLOW_HEIGHT = 212.8;

	private BackdropLayer() {}

	static void drawRays(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double strength = RAYS_FADE_IN.progress(frame.cardTime) * (1 - RAYS_FADE_OUT.progress(frame.cardTime));
		if (strength <= 0) return;
		drawGlow(graphics, frame, 0, RAY_GLOW_SIZE, RAY_GLOW_SIZE, strength * RAY_GLOW_STRENGTH);
		for (int ray = 0; ray < RAYS; ray++) drawRay(graphics, frame, ray, strength);
	}

	private static void drawRay(GuiGraphicsExtractor graphics, PopupFrame frame, int ray, double strength) {
		double sway = SWAY * Math.sin(frame.cardTime * SWAY_SPEED + ray * SWAY_DELAY_PER_RAY);
		double angle = STRAIGHT_UP + (ray - MIDDLE_RAY) * ANGLE_BETWEEN_RAYS + sway;
		double length = RAY_LENGTH + RAY_LENGTH_CHANGE * Math.sin(ray * LENGTH_STEP_PER_RAY);
		double halfAngle = THINNEST_RAY + WIDER_EACH_STEP * (ray % RAY_WIDTHS);
		double longer = length / RayPainter.LENGTH;
		double wider = longer * Math.tan(halfAngle) / Math.tan(RayPainter.HALF_ANGLE);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.rotate((float) angle);
		pose.scale((float) longer, (float) wider);
		PictureBrush.draw(graphics, frame.pictures.still(StillPicture.RAY), frame.colour, frame.fade * strength);
		pose.popMatrix();
	}

	static void drawBand(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double strength = BAND_STRENGTH * easeOut(BAND_FADES_IN.progress(frame.textTime));
		if (strength <= 0) return;
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0, BAND_Y);
		pose.scale((float) (BAND_WIDTH / GlowPainter.BAND_WIDTH), (float) (BAND_HEIGHT / GlowPainter.BAND_HEIGHT));
		PictureBrush.draw(graphics, frame.pictures.still(StillPicture.BAND), frame.colour, frame.fade * strength);
		pose.popMatrix();
	}

	static void drawTitleGlow(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double strength = TITLE_GLOW_STRENGTH * TITLE_GLOW_FADES_IN.progress(frame.textTime);
		if (strength <= 0) return;
		drawGlow(graphics, frame, TITLE_GLOW_Y, TITLE_GLOW_WIDTH, TITLE_GLOW_HEIGHT, strength);
	}

	private static void drawGlow(GuiGraphicsExtractor graphics, PopupFrame frame, int glowTop,
			double width, double height, double strength) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0, glowTop);
		pose.scale((float) (width / GlowPainter.SIZE), (float) (height / GlowPainter.SIZE));
		PictureBrush.draw(graphics, frame.pictures.still(StillPicture.TITLE_GLOW), frame.colour, frame.fade * strength);
		pose.popMatrix();
	}
}
