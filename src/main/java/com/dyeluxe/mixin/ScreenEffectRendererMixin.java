package com.dyeluxe.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.dyeluxe.TotemDice;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.item.ItemDisplayContext;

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
		if (mode == TotemDice.Mode.SMALL) {
			var client = Minecraft.getInstance();
			var row = TotemDice.row();
			boolean broken = TotemDice.pastPeak(act.ticks, partial) && row.stream().anyMatch(TotemDice.Spot::deleted);
			if (broken) TotemDice.breakItems(act.offX, act.offY);
			float shrink = TotemDice.shrink(client.getWindow().getWidth() / (float) Math.max(1, client.getWindow().getHeight()));
			try {
				for (TotemDice.Spot spot : row) {
					if (broken && spot.deleted()) continue;
					var each = new PlayerRenderState.ItemActivationRenderState(spot.stack(), act.ticks, act.offX, act.offY);
					client.getItemModelResolver().updateForTopItem(each.itemState, each.item, ItemDisplayContext.FIXED, client.level, null, 0);
					float size = shrink * TotemDice.smallSize(each.itemState, each.item);
					state.itemActivation = each;
					pose.pushPose();
					pose.last().pose().mul(new org.joml.Matrix4f().m20(-TotemDice.shift(spot.at(), shrink) / TotemDice.depth(act.ticks, partial)));
					pose.scale(size, size, 1);
					original.call(state, pose, partial, out);
					pose.popPose();
				}
			} finally {
				state.itemActivation = act;
			}
			return;
		}
		original.call(state, pose, partial, out);
	}
}
