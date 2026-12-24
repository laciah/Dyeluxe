package com.dyeluxe.mixin;

import com.dyeluxe.screenshot.AutoScreenshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenClickMixin {
	@Inject(method = "defaultHandleClickEvent", at = @At("HEAD"), cancellable = true)
	private static void dyeluxe$copyShot(ClickEvent event, Minecraft client, Screen screen, CallbackInfo callback) {
		if (event instanceof ClickEvent.OpenFile open && AutoScreenshot.copy(open.file())) callback.cancel();
	}
}
