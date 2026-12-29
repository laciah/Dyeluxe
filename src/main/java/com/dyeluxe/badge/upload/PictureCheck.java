package com.dyeluxe.badge.upload;

import com.dyeluxe.file.PngSize;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

final class PictureCheck {
	private PictureCheck() {}

	static void check(byte[] png, UploadedPicture picture) throws IOException {
		if (png.length > PictureFiles.BIGGEST_FILE) throw new IOException("picture is too big");
		if (!fingerprint(png).equals(picture.file())) throw new IOException("picture is not the listed one");
		PngSize size = PngSize.read(png);
		if (size == null) throw new IOException("picture is not a PNG");
		if (!size.equals(new PngSize(picture.width(), picture.height()))) throw new IOException("picture has the wrong size");
	}

	private static String fingerprint(byte[] png) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(png));
		} catch (NoSuchAlgorithmException impossible) {
			throw new IllegalStateException(impossible);
		}
	}
}
