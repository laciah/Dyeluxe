package com.dyeluxe.badge.upload;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.util.function.Supplier;

record PictureProvider(NativeImage image, Identifier sheetName, Supplier<PictureSheet> sheet) implements GlyphProvider {
	static PictureProvider read(byte[] png, UploadedPicture listed) throws IOException {
		NativeImage image = NativeImage.read(png);
		if (image.getWidth() != listed.width() || image.getHeight() != listed.height()) {
			image.close();
			throw new IOException("picture has the wrong size");
		}
		Identifier sheetName = PictureSheet.nameOf(listed);
		return new PictureProvider(image, sheetName, Suppliers.memoize(() -> PictureSheet.addToGame(image, sheetName)));
	}

	@Override
	public UnbakedGlyph getGlyph(int letter) {
		for (PictureSize size : PictureSize.values()) {
			if (letter == size.letter) return new PictureLetter(image, sheetName, sheet, size);
		}
		return null;
	}

	@Override
	public IntSet getSupportedGlyphs() {
		IntSet letters = new IntOpenHashSet();
		for (PictureSize size : PictureSize.values()) letters.add(size.letter);
		return letters;
	}

	@Override
	public void close() {
		image.close();
	}
}
