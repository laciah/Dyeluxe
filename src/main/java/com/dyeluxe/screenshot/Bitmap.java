package com.dyeluxe.screenshot;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.ARGB;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

final class Bitmap {
	private static final int FILE_HEADER_SIZE = 14;
	private static final int PICTURE_HEADER_SIZE = 40;
	private static final int HEADER_SIZE = FILE_HEADER_SIZE + PICTURE_HEADER_SIZE;
	private static final short COLOUR_LAYERS = 1;
	private static final int BYTES_PER_PIXEL = 3;
	private static final short BITS_PER_PIXEL = 24;
	private static final int ROWS_ALIGN_TO = 4;
	private static final int NOT_USED = 0;

	private Bitmap() {}

	static byte[] fromPng(byte[] png) throws IOException {
		try (NativeImage image = NativeImage.read(png)) {
			return encode(image.getWidth(), image.getHeight(), image.getPixels());
		}
	}

	static byte[] encode(int width, int height, int[] pixels) {
		int rowSize = Math.ceilDiv(width * BYTES_PER_PIXEL, ROWS_ALIGN_TO) * ROWS_ALIGN_TO;
		ByteBuffer file = ByteBuffer.allocate(HEADER_SIZE + rowSize * height).order(ByteOrder.LITTLE_ENDIAN);
		putFileHeader(file);
		putPictureHeader(file, width, height, rowSize);
		for (int pixelY = 0; pixelY < height; pixelY++) {
			file.position(HEADER_SIZE + pixelY * rowSize);
			int upsideDownRow = (height - 1 - pixelY) * width;
			for (int pixelX = 0; pixelX < width; pixelX++) putPixel(file, pixels[upsideDownRow + pixelX]);
		}
		return file.array();
	}

	private static void putFileHeader(ByteBuffer file) {
		file.put((byte) 'B').put((byte) 'M');
		file.putInt(file.capacity());
		file.putInt(NOT_USED);
		file.putInt(HEADER_SIZE);
	}

	private static void putPictureHeader(ByteBuffer file, int width, int height, int rowSize) {
		file.putInt(PICTURE_HEADER_SIZE);
		file.putInt(width).putInt(height);
		file.putShort(COLOUR_LAYERS).putShort(BITS_PER_PIXEL);
		file.putInt(NOT_USED);
		file.putInt(rowSize * height);
		file.putInt(NOT_USED).putInt(NOT_USED).putInt(NOT_USED).putInt(NOT_USED);
	}

	private static void putPixel(ByteBuffer file, int colour) {
		file.put((byte) ARGB.blue(colour)).put((byte) ARGB.green(colour)).put((byte) ARGB.red(colour));
	}
}
