package com.dyeluxe.pirate.art;

import net.minecraft.util.ARGB;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static com.dyeluxe.pirate.art.Ink.ink;
import static com.dyeluxe.pirate.art.Ink.solid;

public final class GlowPainter {
	public static final int SIZE = 128;
	public static final int BAND_WIDTH = 256;
	public static final int BAND_HEIGHT = 64;

	private static final double HALF_A_PIXEL = 0.5;
	private static final double SOFT_SIDE_WIDTH = 0.3;
	private static final double SOFT_EDGE_HEIGHT = 6;
	private static final int SOLID = 255;

	private GlowPainter() {}

	static Painting paintGlow() {
		BufferedImage image = Raster.blank(SIZE, SIZE);
		Graphics2D pen = Raster.pen(image);
		double middle = SIZE / 2.0;
		pen.setPaint(Fade.from(solid(Ink.PALE)).to(ink(Ink.PALE, 0)).outward(middle, middle, middle));
		pen.fillRect(0, 0, SIZE, SIZE);
		pen.dispose();
		return new Painting(image, SIZE / 2f, SIZE / 2f, 1, 1);
	}

	static Painting paintBand() {
		BufferedImage image = Raster.blank(BAND_WIDTH, BAND_HEIGHT);
		int[] pixels = Raster.pixels(image);
		for (int pixelY = 0; pixelY < BAND_HEIGHT; pixelY++) {
			double distanceToEdge = Math.min(pixelY + HALF_A_PIXEL, BAND_HEIGHT - pixelY - HALF_A_PIXEL);
			double strength = Math.min(1, distanceToEdge / SOFT_EDGE_HEIGHT);
			for (int pixelX = 0; pixelX < BAND_WIDTH; pixelX++) {
				double opacity = strength * strengthAcross((pixelX + HALF_A_PIXEL) / BAND_WIDTH);
				pixels[pixelY * BAND_WIDTH + pixelX] = ARGB.color((int) Math.round(opacity * SOLID), Ink.BLACK);
			}
		}
		return new Painting(image, BAND_WIDTH / 2f, BAND_HEIGHT / 2f, 1, 1);
	}

	private static double strengthAcross(double across) {
		double distanceToSide = Math.min(across, 1 - across);
		return Math.min(1, distanceToSide / SOFT_SIDE_WIDTH);
	}
}
