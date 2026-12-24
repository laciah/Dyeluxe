package com.dyeluxe.mixin;

import com.dyeluxe.totem.PopItems;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@WrapMethod(method = "renderItemActivationAnimation")
	private void dyeluxe$drawPop(PlayerRenderState state, PoseStack pose, float partial,
			SubmitNodeCollector collector, Operation<Void> original) {
		PopItems.draw(state, pose, partial, collector, original);
	}
}
