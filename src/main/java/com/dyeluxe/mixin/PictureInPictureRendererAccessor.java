package com.dyeluxe.mixin;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;

@Mixin(PictureInPictureRenderer.class)
public interface PictureInPictureRendererAccessor {
	@Accessor("textureView")
	GpuTextureView dyeluxe$textureView();
}
