package com.dyeluxe.mixin;

import com.dyeluxe.totem.TotemPop;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
	@Inject(method = "displayItemActivation", at = @At("HEAD"))
	private void dyeluxe$popStarts(ItemStack stack, CallbackInfo callback) {
		TotemPop.onActivation();
	}
}
