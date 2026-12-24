package com.dyeluxe.dye;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.ARGB;

import java.io.IOException;
import java.nio.ByteBuffer;

final class Skin {
	private static final int SKIN_WIDTH = 64;
	private static final int NEW_SKIN_HEIGHT = 64;
	private static final int OLD_SKIN_HEIGHT = 32;
	private static final int FACE = 8;
	private static final int HAT_RIGHT_OF_HEAD = 32;
	private static final int[][] FACE_CORNERS = {{8, 8}, {0, 8}, {16, 8}, {24, 8}, {8, 0}, {16, 0}};

	private static final long PNG_START = 0x89504E470D0A1A0AL;
	private static final int WIDTH_POSITION = 16;
	private static final int HEIGHT_POSITION = 20;
	private static final int PNG_HEADER_SIZE = 24;

	private static final double RED_BRIGHTNESS = 0.2126;
	private static final double GREEN_BRIGHTNESS = 0.7152;
	private static final double BLUE_BRIGHTNESS = 0.0722;

	private final int width;
	private final int height;
	private final int[] pixels;
	private final int[] faces;

	private Skin(int width, int height, int[] pixels) {
		this.width = width;
		this.height = height;
		this.pixels = pixels;
		faces = cutFaces();
	}

	static Skin decode(byte[] png) throws IOException {
		if (!isSkinSized(png)) throw new IOException("not a skin");
		try (NativeImage image = NativeImage.read(png)) {
			int width = image.getWidth();
			int height = image.getHeight();
			if (!isSkinSize(width, height)) throw new IOException("not a skin: " + width + "x" + height);
			return new Skin(width, height, image.getPixels());
		}
	}

	static boolean isSkinSized(byte[] png) {
		if (png.length < PNG_HEADER_SIZE) return false;
		ByteBuffer header = ByteBuffer.wrap(png);
		boolean isPng = header.getLong(0) == PNG_START;
		return isPng && isSkinSize(header.getInt(WIDTH_POSITION), header.getInt(HEIGHT_POSITION));
	}

	private static boolean isSkinSize(int width, int height) {
		return width == SKIN_WIDTH && (height == NEW_SKIN_HEIGHT || height == OLD_SKIN_HEIGHT);
	}

	int[] faces() {
		return faces;
	}

	NativeImage image(boolean grey) {
		NativeImage image = new NativeImage(width, height, true);
		for (int pixelY = 0; pixelY < height; pixelY++) {
			for (int pixelX = 0; pixelX < width; pixelX++) {
				int colour = pixel(pixelX, pixelY);
				image.setPixel(pixelX, pixelY, grey ? grey(colour) : colour);
			}
		}
		return image;
	}

	private static int grey(int colour) {
		double brightness = RED_BRIGHTNESS * ARGB.red(colour)
				+ GREEN_BRIGHTNESS * ARGB.green(colour)
				+ BLUE_BRIGHTNESS * ARGB.blue(colour);
		int light = (int) Math.round(brightness);
		return ARGB.color(ARGB.alpha(colour), light, light, light);
	}

	private int[] cutFaces() {
		int[] cut = new int[FACE_CORNERS.length * FACE * FACE];
		int next = 0;
		for (int[] corner : FACE_CORNERS) {
			for (int pixelY = 0; pixelY < FACE; pixelY++) {
				for (int pixelX = 0; pixelX < FACE; pixelX++) cut[next++] = hatOrHead(corner[0] + pixelX, corner[1] + pixelY);
			}
		}
		return cut;
	}

	private int hatOrHead(int pixelX, int pixelY) {
		int hat = pixel(HAT_RIGHT_OF_HEAD + pixelX, pixelY);
		boolean hatIsSeeThrough = ARGB.alpha(hat) == 0;
		return hatIsSeeThrough ? pixel(pixelX, pixelY) : hat;
	}

	private int pixel(int pixelX, int pixelY) {
		boolean outside = pixelX < 0 || pixelY < 0 || pixelX >= width || pixelY >= height;
		return outside ? 0 : pixels[pixelY * width + pixelX];
	}
}
