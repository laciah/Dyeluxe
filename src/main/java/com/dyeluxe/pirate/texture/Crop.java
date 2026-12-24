package com.dyeluxe.pirate.texture;

import com.dyeluxe.pirate.art.Painting;
import net.minecraft.util.ARGB;

record Crop(Span across, Span down) {
	static Crop around(Painting painting) {
		int[] pixels = painting.pixels();
		int width = painting.image().getWidth();
		int height = painting.image().getHeight();
		int left = width;
		int right = -1;
		int top = height;
		int bottom = -1;
		for (int pixelY = 0; pixelY < height; pixelY++) {
			int row = pixelY * width;
			int first = 0;
			int last = width - 1;
			while (first < width && isClear(pixels[row + first])) first++;
			if (first == width) continue;
			while (isClear(pixels[row + last])) last--;
			left = Math.min(left, first);
			right = Math.max(right, last);
			top = Math.min(top, pixelY);
			bottom = pixelY;
		}
		if (right < 0) return null;
		Span across = new Span(left, right).padded(width);
		Span down = new Span(top, bottom).padded(height);
		return painting.mipMapped() ? new Crop(across.evened(width), down.evened(height)) : new Crop(across, down);
	}

	private static boolean isClear(int pixel) {
		return ARGB.alpha(pixel) == 0;
	}
}
