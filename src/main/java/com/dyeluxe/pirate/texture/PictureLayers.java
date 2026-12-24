package com.dyeluxe.pirate.texture;

import com.dyeluxe.pirate.art.Painting;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.ARGB;

record PictureLayers(NativeImage[] tint, NativeImage[] white, float originX, float originY, float scaleX, float scaleY) {
	private static final int BARELY_VISIBLE = ARGB.color(1, 0);
	private static final int SOLID = 255;

	static PictureLayers of(Painting painting) {
		if (painting == null) return null;
		Crop crop = Crop.around(painting);
		if (crop == null) return null;
		int left = crop.across().first();
		int top = crop.down().first();
		int width = crop.across().length();
		int height = crop.down().length();
		int[] pixels = painting.pixels();
		int[] tint = new int[width * height];
		int[] white = new int[width * height];
		int rowLength = painting.image().getWidth();
		boolean anyWhite = false;
		for (int pixelY = 0; pixelY < height; pixelY++) {
			for (int pixelX = 0; pixelX < width; pixelX++) {
				int pixel = pixels[(pixelY + top) * rowLength + pixelX + left];
				int alpha = ARGB.alpha(pixel);
				if (alpha == 0) continue;
				int dyeShare = share(ARGB.red(pixel), alpha);
				int whiteShare = share(ARGB.green(pixel), alpha);
				tint[pixelY * width + pixelX] = ARGB.color(alpha, dyeShare, dyeShare, dyeShare);
				white[pixelY * width + pixelX] = ARGB.color(0, whiteShare, whiteShare, whiteShare);
				anyWhite |= whiteShare > 0;
			}
		}
		boolean mipMapped = painting.mipMapped();
		return new PictureLayers(
				new PixelLevel(tint, width, height).toImages(mipMapped, 0),
				anyWhite ? new PixelLevel(white, width, height).toImages(mipMapped, BARELY_VISIBLE) : null,
				painting.originX() - left, painting.originY() - top, painting.scaleX(), painting.scaleY());
	}

	private static int share(int ink, int alpha) {
		return (ink * alpha + SOLID / 2) / SOLID;
	}
}
