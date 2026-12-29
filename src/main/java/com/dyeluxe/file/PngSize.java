package com.dyeluxe.file;

import java.nio.ByteBuffer;

public record PngSize(int width, int height) {
	private static final long PNG_START = 0x89504E470D0A1A0AL;
	private static final int SIZE_CHUNK = 0x49484452;
	private static final int SIZE_CHUNK_AT = 12;
	private static final int WIDTH_AT = 16;
	private static final int HEIGHT_AT = 20;
	private static final int HEADER_LENGTH = 24;

	public static PngSize read(byte[] file) {
		if (file.length < HEADER_LENGTH) return null;
		ByteBuffer header = ByteBuffer.wrap(file);
		boolean isPng = header.getLong(0) == PNG_START && header.getInt(SIZE_CHUNK_AT) == SIZE_CHUNK;
		return isPng ? new PngSize(header.getInt(WIDTH_AT), header.getInt(HEIGHT_AT)) : null;
	}
}
