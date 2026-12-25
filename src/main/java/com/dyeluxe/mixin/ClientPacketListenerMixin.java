package com.dyeluxe.mixin;

import com.dyeluxe.drop.DyeDrops;
import com.dyeluxe.dungeon.chest.CaseOpening;
import com.dyeluxe.dye.DyeCollection;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
	@WrapWithCondition(method = "handleSystemChat", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/multiplayer/chat/ChatListener;handleSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
	private boolean dyeluxe$holdDrop(ChatListener chat, Component message, boolean alwaysTrue) {
		return DyeDrops.onServerMessage(message);
	}

	@Inject(method = "handleContainerContent", at = @At("TAIL"))
	private void dyeluxe$menuItems(ClientboundContainerSetContentPacket packet, CallbackInfo callback) {
		DyeCollection.onItems(packet.items());
		CaseOpening.onItemsChanged();
	}

	@Inject(method = "handleContainerSetSlot", at = @At("TAIL"))
	private void dyeluxe$menuItem(ClientboundContainerSetSlotPacket packet, CallbackInfo callback) {
		DyeCollection.onItem(packet.getItem());
		CaseOpening.onItemsChanged();
	}
}
