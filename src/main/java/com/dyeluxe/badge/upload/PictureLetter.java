package com.dyeluxe.badge.upload;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

record PictureLetter(NativeImage image, Identifier sheetName, Supplier<PictureSheet> sharedSheet, PictureSize size) implements UnbakedGlyph {
	private static final int SPACE_AFTER = 1;
	private static final float SHEET_START = 0;
	private static final float SHEET_END = 1;

	@Override
	public GlyphInfo info() {
		return GlyphInfo.simple(Math.round(shown(image.getWidth())) + SPACE_AFTER - size.closerToName);
	}

	@Override
	public BakedGlyph bake(Stitcher stitcher) {
		PictureSheet sheet = sharedSheet.get();
		float border = shown(PictureCopies.borderOf(image));
		float width = shown(sheet.getTexture().getWidth(0));
		float height = shown(sheet.getTexture().getHeight(0));
		float left = -border - size.closerToName;
		float top = size.top - border;
		return new BakedSheetGlyph(info(), GlyphRenderTypes.createForColorTexture(sheetName), sheet.getTextureView(),
				SHEET_START, SHEET_END, SHEET_START, SHEET_END, left, left + width, top, top + height);
	}

	private float shown(int pixels) {
		return pixels * size.height / image.getHeight();
	}
}
