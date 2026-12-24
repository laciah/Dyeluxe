package com.dyeluxe.pirate.art;

import com.dyeluxe.pirate.art.InkStops.Sample;
import com.dyeluxe.pirate.art.InkStops.Stop;
import com.dyeluxe.pirate.timeline.RingMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.util.ARGB;

import java.awt.image.BufferedImage;

import static com.dyeluxe.render.Easing.clamp;
import static com.dyeluxe.render.Easing.progress;

final class RingPainter {
	private static final double HALF_A_PIXEL = 0.5;
	private static final double LARGEST_PICTURE = 440;
	private static final double SMALLEST_HOLE = 1;
	private static final double SOFT_INNER_EDGE = 14;
	private static final double SOFT_OUTER_EDGE = 22;
	private static final double WHITE_PART_OF_DISC = 0.6;
	private static final double PALE_STRENGTH = 0.85;

	private static final TimeSpan HAZE_FADES_OUT = new TimeSpan(1.59, 1.62);
	private static final double HAZE_IN_MIDDLE = 0.15;
	private static final double HAZE_AT_EDGE = 0.45;
	private static final int SOLID = 255;

	private final double inner;
	private final double start;
	private final double end;
	private final double hazeStrength;
	private final InkStops band;
	private final InkStops haze;
	private final Sample bandInk = new Sample();
	private final Sample hazeInk = new Sample();

	private RingPainter(double inner, double outer, double strength, double time) {
		this.inner = inner;
		start = Math.max(0, inner - SOFT_INNER_EDGE);
		end = outer + SOFT_OUTER_EDGE;
		hazeStrength = (1 - HAZE_FADES_OUT.progress(time)) * strength;
		band = inner < SMALLEST_HOLE ? disc(outer, strength) : band(outer, strength);
		haze = new InkStops(
				new Stop(0, Ink.PALE, HAZE_IN_MIDDLE * hazeStrength),
				new Stop(1, Ink.LIGHT, HAZE_AT_EDGE * hazeStrength));
	}

	static Painting paint(int frame, double screen) {
		double outer = RingMotion.outer(frame);
		double strength = RingMotion.strength(frame);
		if (outer <= 1 || strength <= 0) return null;
		return new RingPainter(RingMotion.inner(frame), outer, strength, RingMotion.timeOf(frame)).paint(screen);
	}

	private InkStops disc(double outer, double strength) {
		return new InkStops(
				new Stop(0, Ink.WHITE, strength),
				new Stop(clamp(outer * WHITE_PART_OF_DISC / (end - start)), Ink.WHITE, strength),
				new Stop(across(outer), Ink.PALE, PALE_STRENGTH * strength),
				new Stop(1, Ink.LIGHT, 0));
	}

	private InkStops band(double outer, double strength) {
		return new InkStops(
				new Stop(0, Ink.LIGHT, 0),
				new Stop(across(inner), Ink.PALE, PALE_STRENGTH * strength),
				new Stop(across((inner + outer) / 2), Ink.WHITE, strength),
				new Stop(across(outer), Ink.PALE, PALE_STRENGTH * strength),
				new Stop(1, Ink.LIGHT, 0));
	}

	private double across(double radius) {
		return clamp((radius - start) / (end - start));
	}

	private Painting paint(double screen) {
		double scale = Math.min(screen, LARGEST_PICTURE / end);
		int size = (int) Math.ceil(end * scale) + 1;
		BufferedImage quarter = Raster.blank(size, size);
		int[] pixels = Raster.pixels(quarter);
		for (int pixelY = 0; pixelY < size; pixelY++) {
			for (int pixelX = 0; pixelX <= pixelY; pixelX++) {
				int pixel = pixelAt(Math.hypot(pixelX + HALF_A_PIXEL, pixelY + HALF_A_PIXEL) / scale);
				pixels[pixelY * size + pixelX] = pixel;
				pixels[pixelX * size + pixelY] = pixel;
			}
		}
		return new Painting(quarter, 0, 0, (float) (1 / scale), (float) (1 / scale));
	}

	private int pixelAt(double radius) {
		if (radius >= end) return 0;
		band.sample((radius - start) / (end - start), bandInk);
		hazeInk.alpha = 0;
		if (hazeStrength > 0 && radius < inner) haze.sample(radius / inner, hazeInk);
		double opacity = bandInk.alpha + hazeInk.alpha * (1 - bandInk.alpha);
		if (opacity <= 0) return 0;
		int dye = blend(bandInk.dye, hazeInk.dye, opacity);
		int white = blend(bandInk.white, hazeInk.white, opacity);
		return ARGB.color((int) Math.round(opacity * SOLID), dye, white, 0);
	}

	private int blend(double bandShare, double hazeShare, double opacity) {
		double fromBand = bandShare * bandInk.alpha;
		double fromHaze = hazeShare * hazeInk.alpha * (1 - bandInk.alpha);
		return (int) Math.round((fromBand + fromHaze) / opacity * SOLID);
	}
}
