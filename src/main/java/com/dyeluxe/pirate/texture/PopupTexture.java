package com.dyeluxe.pirate.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;

final class PopupTexture extends AbstractTexture {
	PopupTexture(String label, NativeImage[] levels) {
		GpuDevice device = RenderSystem.getDevice();
		texture = device.createTexture(label, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM,
				levels[0].getWidth(), levels[0].getHeight(), 1, levels.length);
		textureView = device.createTextureView(texture);
		sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, levels.length > 1);
		CommandEncoder encoder = device.createCommandEncoder();
		for (int level = 0; level < levels.length; level++) {
			encoder.writeToTexture(texture, levels[level], level, 0, 0, 0);
			levels[level].close();
		}
	}
}
