package com.dyeluxe.pirate.art;

import java.awt.image.BufferedImage;

public record Painting(BufferedImage image, float originX, float originY, float scaleX, float scaleY, boolean mipMapped) {
	Painting(BufferedImage image, float originX, float originY, float scaleX, float scaleY) {
		this(image, originX, originY, scaleX, scaleY, false);
	}

	public int[] pixels() {
		return Raster.pixels(image);
	}
}
