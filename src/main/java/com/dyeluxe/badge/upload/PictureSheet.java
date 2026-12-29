package com.dyeluxe.badge.upload;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.badge.SmoothPictures;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

final class PictureSheet extends AbstractTexture {
	private static final int ONE_LAYER = 1;
	private static final int FIRST_LAYER = 0;

	static Identifier nameOf(UploadedPicture picture) {
		return Dyeluxe.id("badge_picture/" + picture.file());
	}

	static PictureSheet addToGame(NativeImage picture, Identifier name) {
		PictureSheet sheet = new PictureSheet(picture, name);
		Minecraft.getInstance().getTextureManager().register(name, sheet);
		return sheet;
	}

	private PictureSheet(NativeImage picture, Identifier name) {
		NativeImage[] copies = PictureCopies.of(picture, name);
		GpuDevice device = RenderSystem.getDevice();
		texture = device.createTexture(name::toString, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
				GpuFormat.RGBA8_UNORM, copies[0].getWidth(), copies[0].getHeight(), ONE_LAYER, copies.length);
		textureView = device.createTextureView(texture);
		sampler = SmoothPictures.sampler();
		CommandEncoder encoder = device.createCommandEncoder();
		for (int size = 0; size < copies.length; size++) {
			encoder.writeToTexture(texture, copies[size], size, FIRST_LAYER, 0, 0);
			copies[size].close();
		}
		SmoothPictures.remember(textureView);
	}

	@Override
	public void close() {
		SmoothPictures.forget(textureView);
		super.close();
	}
}
