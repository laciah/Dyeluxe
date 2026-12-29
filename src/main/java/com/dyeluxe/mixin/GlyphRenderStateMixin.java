package com.dyeluxe.mixin;

import com.dyeluxe.badge.SmoothPictures;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.state.gui.GlyphRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GlyphRenderState.class)
abstract class GlyphRenderStateMixin {
	@Shadow
	@Final
	private TextRenderable renderable;

	@ModifyExpressionValue(method = "textureSetup", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/systems/SamplerCache;getClampToEdge(Lcom/mojang/renderpearl/api/textures/FilterMode;)Lcom/mojang/renderpearl/api/textures/GpuSampler;"))
	private GpuSampler dyeluxe$smoothBadges(GpuSampler sharp) {
		return SmoothPictures.contains(renderable.textureView()) ? SmoothPictures.sampler() : sharp;
	}
}
