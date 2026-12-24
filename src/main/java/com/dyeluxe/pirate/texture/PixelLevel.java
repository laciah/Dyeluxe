package com.dyeluxe.pirate.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.List;

record PixelLevel(int[] pixels, int width, int height) {
	private static final int MOST_LEVELS = 6;
	private static final int SMALLEST_SIDE = 8;
	private static final int PIXELS_IN_SQUARE = 4;

	NativeImage[] toImages(boolean mipMapped, int alphaMark) {
		List<PixelLevel> levels = new ArrayList<>();
		levels.add(this);
		while (mipMapped && levels.size() < MOST_LEVELS && levels.getLast().canHalve()) {
			levels.add(levels.getLast().halved());
		}
		NativeImage[] images = new NativeImage[levels.size()];
		for (int index = 0; index < images.length; index++) images[index] = levels.get(index).toImage(alphaMark);
		return images;
	}

	private boolean canHalve() {
		return Math.min(width, height) / 2 >= SMALLEST_SIDE;
	}

	private PixelLevel halved() {
		int halfWidth = width / 2;
		int halfHeight = height / 2;
		int[] half = new int[halfWidth * halfHeight];
		for (int pixelY = 0; pixelY < halfHeight; pixelY++) {
			for (int pixelX = 0; pixelX < halfWidth; pixelX++) {
				int above = 2 * pixelY * width + 2 * pixelX;
				int below = above + width;
				half[pixelY * halfWidth + pixelX] = average(pixels[above], pixels[above + 1], pixels[below], pixels[below + 1]);
			}
		}
		return new PixelLevel(half, halfWidth, halfHeight);
	}

	private static int average(int... square) {
		int alpha = 0;
		int red = 0;
		int green = 0;
		int blue = 0;
		for (int pixel : square) {
			alpha += ARGB.alpha(pixel);
			red += ARGB.red(pixel);
			green += ARGB.green(pixel);
			blue += ARGB.blue(pixel);
		}
		return ARGB.color(average(alpha), average(red), average(green), average(blue));
	}

	private static int average(int total) {
		return (total + PIXELS_IN_SQUARE / 2) / PIXELS_IN_SQUARE;
	}

	private NativeImage toImage(int alphaMark) {
		NativeImage image = new NativeImage(width, height, true);
		for (int pixelY = 0; pixelY < height; pixelY++) {
			for (int pixelX = 0; pixelX < width; pixelX++) {
				int pixel = pixels[pixelY * width + pixelX];
				if (pixel != 0) image.setPixel(pixelX, pixelY, pixel | alphaMark);
			}
		}
		return image;
	}
}
