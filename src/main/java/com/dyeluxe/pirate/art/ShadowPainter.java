package com.dyeluxe.pirate.art;

import net.minecraft.util.ARGB;

import java.awt.Color;
import java.awt.image.BufferedImage;

final class ShadowPainter {
	private static final int SIZE = 320;
	private static final int BLUR = 14;
	private static final int BLUR_PASSES = 3;
	private static final int BLUR_WIDTH = 2 * BLUR + 1;
	private static final double SIZE_BEHIND_CARD = 1.03;
	private static final float DARKNESS = 0.5f;
	private static final float SOLID = 255;

	private ShadowPainter() {}

	static Painting paint() {
		float[] shade = cardShape();
		blur(shade);
		BufferedImage image = Raster.blank(SIZE, SIZE);
		int[] pixels = Raster.pixels(image);
		for (int index = 0; index < pixels.length; index++) {
			pixels[index] = ARGB.color(Math.round(shade[index] * DARKNESS * SOLID), Ink.BLACK);
		}
		return new Painting(image, SIZE / 2f, SIZE / 2f, 1, 1);
	}

	private static float[] cardShape() {
		Canvas canvas = new Canvas(SIZE, SIZE, SIZE / 2.0, SIZE / 2.0, 1, 1);
		canvas.pen.setColor(Color.WHITE);
		canvas.pen.fill(Outline.of(Outline.scaled(CardPainter.FRAME, SIZE_BEHIND_CARD)));
		int[] pixels = Raster.pixels(canvas.image());
		float[] shape = new float[pixels.length];
		for (int index = 0; index < shape.length; index++) shape[index] = ARGB.alpha(pixels[index]) / SOLID;
		return shape;
	}

	private static void blur(float[] values) {
		float[] line = new float[SIZE];
		for (int pass = 0; pass < BLUR_PASSES; pass++) {
			for (int pixelY = 0; pixelY < SIZE; pixelY++) blurLine(values, pixelY * SIZE, 1, line);
			for (int pixelX = 0; pixelX < SIZE; pixelX++) blurLine(values, pixelX, SIZE, line);
		}
	}

	private static void blurLine(float[] values, int start, int step, float[] line) {
		for (int index = 0; index < SIZE; index++) line[index] = values[start + index * step];
		float share = 1f / BLUR_WIDTH;
		float sum = 0;
		for (int index = -BLUR; index <= BLUR; index++) sum += line[nearest(index)];
		for (int index = 0; index < SIZE; index++) {
			values[start + index * step] = sum * share;
			float next = line[nearest(index + BLUR + 1)];
			float oldest = line[nearest(index - BLUR)];
			sum += next - oldest;
		}
	}

	private static int nearest(int index) {
		return Math.clamp(index, 0, SIZE - 1);
	}
}
