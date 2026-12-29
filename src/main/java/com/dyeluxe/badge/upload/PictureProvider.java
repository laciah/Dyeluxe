package com.dyeluxe.badge.upload;

import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.io.IOException;

record PictureProvider(PictureLetter picture) implements GlyphProvider {
	static final char LETTER = '\uE000';

	static PictureProvider read(byte[] png, UploadedPicture listed) throws IOException {
		NativeImage image = NativeImage.read(png);
		if (image.getWidth() != listed.width() || image.getHeight() != listed.height()) {
			image.close();
			throw new IOException("picture has the wrong size");
		}
		return new PictureProvider(new PictureLetter(image, PictureSheet.nameOf(listed)));
	}

	@Override
	public UnbakedGlyph getGlyph(int letter) {
		return letter == LETTER ? picture : null;
	}

	@Override
	public IntSet getSupportedGlyphs() {
		return IntSet.of(LETTER);
	}

	@Override
	public void close() {
		picture.image().close();
	}
}
