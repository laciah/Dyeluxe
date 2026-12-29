package com.dyeluxe.mixin.skyblocker;

import com.dyeluxe.badge.NameBadges;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "de.hysky.skyblocker.skyblock.tabhud.widget.DungeonPlayerWidget")
abstract class DungeonPlayerWidgetMixin {
	@ModifyReturnValue(method = "removeDungeonClass", at = @At("RETURN"))
	private Component dyeluxe$addBadge(Component entry) {
		return entry == null ? null : NameBadges.inTabList(entry);
	}
}
