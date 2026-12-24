package com.dyeluxe.pirate.art;

import net.minecraft.util.ARGB;

import java.awt.image.BufferedImage;

final class Shrinker {
	static final int OVERSIZE = 4;

	private Shrinker() {}

	static Painting toAnySize(Painting painting) {
		return shrink(painting, OVERSIZE / 2, true);
	}

	static Painting toScreen(Painting painting) {
		return shrink(painting, OVERSIZE, false);
	}

	private static Painting shrink(Painting painting, int factor, boolean mipMapped) {
		BufferedImage image = painting.image();
		int width = Math.max(1, image.getWidth() / factor);
		int height = Math.max(1, image.getHeight() / factor);
		BufferedImage small = Raster.blank(width, height);
		int[] bigPixels = Raster.pixels(image);
		int[] smallPixels = Raster.pixels(small);
		int rowLength = image.getWidth();
		for (int pixelY = 0; pixelY < height; pixelY++) {
			for (int pixelX = 0; pixelX < width; pixelX++) {
				int corner = pixelY * factor * rowLength + pixelX * factor;
				smallPixels[pixelY * width + pixelX] = average(bigPixels, corner, rowLength, factor);
			}
		}
		return new Painting(small, painting.originX() / factor, painting.originY() / factor,
				painting.scaleX() * factor, painting.scaleY() * factor, mipMapped);
	}

	private static int average(int[] pixels, int corner, int rowLength, int factor) {
		int alpha = 0;
		int red = 0;
		int green = 0;
		int blue = 0;
		for (int pixelY = 0; pixelY < factor; pixelY++) {
			for (int pixelX = 0; pixelX < factor; pixelX++) {
				int pixel = pixels[corner + pixelY * rowLength + pixelX];
				int pixelAlpha = ARGB.alpha(pixel);
				alpha += pixelAlpha;
				red += ARGB.red(pixel) * pixelAlpha;
				green += ARGB.green(pixel) * pixelAlpha;
				blue += ARGB.blue(pixel) * pixelAlpha;
			}
		}
		if (alpha == 0) return 0;
		int count = factor * factor;
		int roundedAlpha = (alpha + count / 2) / count;
		return ARGB.color(roundedAlpha, red / alpha, green / alpha, blue / alpha);
	}
}
