package com.dyeluxe.pirate.texture;

import com.dyeluxe.Dyeluxe;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

final class PictureUploader {
	private static final long BYTES_PER_PIXEL = 4;
	private static final double BYTES_PER_MEGABYTE = 1024 * 1024;

	private static long uploadedBytes;

	private PictureUploader() {}

	static Picture upload(String name, PictureLayers layers) {
		if (layers == null) return null;
		return new Picture(upload(name, layers.tint(), layers), upload(name + "_white", layers.white(), layers));
	}

	private static PictureTexture upload(String name, NativeImage[] levels, PictureLayers layers) {
		if (levels == null) return null;
		int width = levels[0].getWidth();
		int height = levels[0].getHeight();
		for (NativeImage level : levels) uploadedBytes += BYTES_PER_PIXEL * level.getWidth() * level.getHeight();
		Identifier id = Dyeluxe.id("popup/" + name);
		Minecraft.getInstance().getTextureManager().register(id, new PopupTexture("Dyeluxe popup " + name, levels));
		return new PictureTexture(id, width, height, layers.originX(), layers.originY(), layers.scaleX(), layers.scaleY());
	}

	static double megabytes() {
		return uploadedBytes / BYTES_PER_MEGABYTE;
	}
}
