package com.dyeluxe.pirate.art;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

final class Canvas {
	final Graphics2D pen;
	private final BufferedImage image;
	private final double originX;
	private final double originY;
	private final double scaleX;
	private final double scaleY;

	Canvas(int width, int height, double originX, double originY, double scaleX, double scaleY) {
		this.originX = originX;
		this.originY = originY;
		this.scaleX = scaleX;
		this.scaleY = scaleY;
		image = Raster.blank(width, height);
		pen = Raster.pen(image);
		pen.translate(originX, originY);
		pen.scale(scaleX, scaleY);
	}

	static Canvas scaled(int width, int height, double originX, double originY, double scaleX, double scaleY) {
		return new Canvas((int) Math.round(width * scaleX), (int) Math.round(height * scaleY),
				originX * scaleX, originY * scaleY, scaleX, scaleY);
	}

	BufferedImage image() {
		pen.dispose();
		return image;
	}

	Painting painting() {
		return new Painting(image(), (float) originX, (float) originY, (float) (1 / scaleX), (float) (1 / scaleY));
	}
}
