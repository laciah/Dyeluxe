package com.dyeluxe.mixin.skyblockpv;

import com.dyeluxe.badge.NameBadges;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "me.owdding.skyblockpv.utils.FakePlayer")
abstract class FakePlayerMixin {
	@Shadow
	@Final
	private GameProfile gameProfile;

	@ModifyExpressionValue(method = "setupRenderState", at = @At(value = "FIELD",
			target = "Lme/owdding/skyblockpv/utils/FakePlayer;customDisplayName:Lnet/minecraft/network/chat/Component;"))
	private Component dyeluxe$addBadge(Component name) {
		return NameBadges.onProfile(gameProfile, name);
	}
}
