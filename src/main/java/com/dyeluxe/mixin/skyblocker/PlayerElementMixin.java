package com.dyeluxe.mixin.skyblocker;

import com.dyeluxe.badge.NameBadges;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "de.hysky.skyblocker.skyblock.tabhud.widget.element.PlayerElement")
abstract class PlayerElementMixin {
	@ModifyExpressionValue(method = "<init>(Lnet/minecraft/client/multiplayer/PlayerInfo;Lnet/minecraft/network/chat/Component;Z)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;getTabListDisplayName()Lnet/minecraft/network/chat/Component;"))
	private Component dyeluxe$addBadge(Component entry) {
		return entry == null ? null : NameBadges.inTabList(entry);
	}
}
