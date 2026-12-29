package com.dyeluxe.badge;

import com.dyeluxe.badge.upload.LoadedPictures;
import com.dyeluxe.hypixel.Hypixel;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class NameBadges {
	private static final OnlineBadges ONLINE = new OnlineBadges();

	private static final int TICKS_BETWEEN_LOOKS = 10;

	private static int ticks;

	private NameBadges() {}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(NameBadges::tick);
	}

	private static void tick(Minecraft client) {
		if (++ticks % TICKS_BETWEEN_LOOKS != 0) return;
		List<OnlineBadges.Wearer> inLobby = Hypixel.featuresOn() ? OnlineBadges.look(badge -> true) : List.of();
		LoadedPictures.keepOnly(inLobby.stream().map(OnlineBadges.Wearer::badge).toList());
	}

	public static Component onNametag(Entity entity, Component nametag) {
		if (nametag == null || !(entity instanceof Player player) || !Hypixel.featuresOn()) return nametag;
		Badge badge = BadgeOwners.badgeOf(player.getUUID());
		if (badge == null || !badge.isReady()) return nametag;
		Component withBadge = BadgeText.afterName(nametag, player.getGameProfile().name(), badge.shown());
		return withBadge == nametag ? BadgeText.atEnd(nametag, badge.shown()) : withBadge;
	}

	public static Component inTabList(Component entry) {
		if (!Hypixel.featuresOn()) return entry;
		List<OnlineBadges.Wearer> wearers = ONLINE.now();
		if (wearers.isEmpty()) return entry;
		String text = entry.getString();
		for (OnlineBadges.Wearer wearer : wearers) {
			if (!text.contains(wearer.name()) || !wearer.badge().isReady()) continue;
			Component withBadge = BadgeText.afterName(entry, wearer.name(), wearer.badge().shown());
			if (withBadge != entry) return withBadge;
		}
		return entry;
	}
}
