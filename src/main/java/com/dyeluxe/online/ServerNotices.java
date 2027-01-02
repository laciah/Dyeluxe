package com.dyeluxe.online;

import com.dyeluxe.badge.BadgeOwners;
import com.dyeluxe.chat.ChatNotice;
import com.dyeluxe.hypixel.Hypixel;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

final class ServerNotices {
	private static final int TICKS_AFTER_JOINING = 100;

	private static boolean warned;

	private ServerNotices() {}

	static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(ServerNotices::tick);
	}

	static void forget() {
		warned = false;
	}

	private static void tick(Minecraft client) {
		if (client.player == null || client.player.tickCount < TICKS_AFTER_JOINING || !Hypixel.featuresOn()) return;
		boolean unreachable = BadgeOwners.unreachable();
		if (unreachable == warned) return;
		warned = unreachable;
		if (unreachable) ChatNotice.WARNING.show("Couldn't connect to Dyeluxe!", "Badges might not show. Trying again every minute.");
		else ChatNotice.SUCCESS.show("Connected to Dyeluxe!");
	}
}
