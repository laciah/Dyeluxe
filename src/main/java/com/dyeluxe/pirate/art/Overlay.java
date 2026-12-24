package com.dyeluxe.pirate.art;

import net.minecraft.util.ARGB;

import java.awt.image.BufferedImage;

final class Overlay {
	private static final float SOLID = 255;

	private Overlay() {}

	static void draw(BufferedImage base, BufferedImage top, BufferedImage mask) {
		int[] basePixels = Raster.pixels(base);
		int[] topPixels = Raster.pixels(top);
		int[] maskPixels = Raster.pixels(mask);
		for (int index = 0; index < basePixels.length; index++) {
			float opacity = opacity(topPixels[index]) * opacity(maskPixels[index]);
			if (opacity > 0) basePixels[index] = blend(basePixels[index], topPixels[index], opacity);
		}
	}

	private static float opacity(int pixel) {
		return ARGB.alpha(pixel) / SOLID;
	}

	private static int blend(int base, int top, float topOpacity) {
		float baseOpacity = opacity(base);
		float total = topOpacity + baseOpacity * (1 - topOpacity);
		return ARGB.color(
				Math.round(total * SOLID),
				blend(ARGB.red(base), baseOpacity, ARGB.red(top), topOpacity, total),
				blend(ARGB.green(base), baseOpacity, ARGB.green(top), topOpacity, total),
				blend(ARGB.blue(base), baseOpacity, ARGB.blue(top), topOpacity, total));
	}

	private static int blend(float base, float baseOpacity, float top, float topOpacity, float total) {
		float mixed = (top * topOpacity + base * baseOpacity * (1 - topOpacity)) / total;
		return Math.min((int) SOLID, Math.round(mixed));
	}
}
