package com.dyeluxe.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.dyeluxe.TotemDice;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@WrapMethod(method = "renderItemActivationAnimation")
	private void dyeluxe$dice(PlayerRenderState state, PoseStack pose, float partial, SubmitNodeCollector out, Operation<Void> original) {
		var act = state.itemActivation;
		TotemDice.Mode mode = act == null ? TotemDice.Mode.NONE : TotemDice.mode();
		if (mode == TotemDice.Mode.DELETED && TotemDice.pastPeak(act.ticks, partial)) {
			TotemDice.shatter(act.offX, act.offY);
			return;
		}
		if (mode == TotemDice.Mode.DOUBLED || mode == TotemDice.Mode.DELETED) {
			for (int side = -1; side <= 1; side += 2) {
				pose.pushPose();
				pose.last().pose().mul(new org.joml.Matrix4f().m20(-side * TotemDice.GAP * (TotemDice.DOUBLE_SIZE + .08f) / TotemDice.depth(act.ticks, partial)));
				pose.scale(TotemDice.DOUBLE_SIZE, TotemDice.DOUBLE_SIZE, 1);
				original.call(state, pose, partial, out);
				pose.popPose();
			}
			return;
		}
		original.call(state, pose, partial, out);
	}
}
