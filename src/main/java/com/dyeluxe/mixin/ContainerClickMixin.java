package com.dyeluxe.mixin;

import com.dyeluxe.dungeon.chest.CroesusRun;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerClickMixin {
	@Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;ILnet/minecraft/client/input/MouseButtonEvent;Lnet/minecraft/world/inventory/ContainerInput;)V",
			at = @At("HEAD"))
	private void dyeluxe$rememberRun(Slot slot, int slotNumber, MouseButtonEvent event, ContainerInput input, CallbackInfo callback) {
		if (slot != null) CroesusRun.onClick(((Screen) (Object) this).getTitle(), slot.getItem());
	}
}
