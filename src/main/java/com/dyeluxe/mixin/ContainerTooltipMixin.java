package com.dyeluxe.mixin;

import com.dyeluxe.dungeon.chest.CroesusTooltip;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerTooltipMixin {
	@ModifyReturnValue(method = "getTooltipFromContainerItem", at = @At("RETURN"))
	private List<Component> dyeluxe$hideLoot(List<Component> lines, ItemStack stack) {
		return CroesusTooltip.hideLoot(((Screen) (Object) this).getTitle(), stack, lines);
	}
}
