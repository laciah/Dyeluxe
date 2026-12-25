package com.dyeluxe.mixin;

import com.dyeluxe.dungeon.chest.CaseOpening;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
abstract class GuiMixin {
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen dyeluxe$openCaseFirst(Screen screen) {
		return CaseOpening.instead(screen);
	}
}
