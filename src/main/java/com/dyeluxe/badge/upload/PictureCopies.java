package com.dyeluxe.badge.upload;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.client.renderer.texture.MipmapGenerator;
import net.minecraft.client.renderer.texture.MipmapStrategy;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

final class PictureCopies {
	private static final int SMALLEST_HEIGHT = 40;
	private static final int BORDERS_IN_HEIGHT = 20;
	private static final float SAME_SEE_THROUGH = 0;

	private PictureCopies() {}

	static int borderOf(NativeImage picture) {
		return Math.max(1, picture.getHeight() / BORDERS_IN_HEIGHT);
	}

	static NativeImage[] of(NativeImage picture, Identifier name) {
		NativeImage biggest = withBorder(picture);
		int smallerCopies = Mth.log2(Math.max(1, picture.getHeight() / SMALLEST_HEIGHT));
		return MipmapGenerator.generateMipLevels(name, new NativeImage[]{biggest}, smallerCopies,
				MipmapStrategy.MEAN, SAME_SEE_THROUGH, biggest.computeTransparency());
	}

	private static NativeImage withBorder(NativeImage picture) {
		int border = borderOf(picture);
		int width = Mth.roundToward(picture.getWidth() + border + border, border);
		int height = picture.getHeight() + border + border;
		NativeImage bordered = new NativeImage(width, height, true);
		picture.copyRect(bordered, 0, 0, border, border, picture.getWidth(), picture.getHeight(), false, false);
		TextureUtil.solidify(bordered);
		return bordered;
	}
}
