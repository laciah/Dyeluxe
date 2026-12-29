package com.dyeluxe.badge;

import com.dyeluxe.badge.upload.LoadedPictures;
import com.dyeluxe.hypixel.Hypixel;
import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class NameBadges {
	private static final OnlineBadges ONLINE = new OnlineBadges();
	private static final ViewedBadge VIEWED = new ViewedBadge();

	private static final int TICKS_BETWEEN_LOOKS = 10;

	private static int ticks;

	private NameBadges() {}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(NameBadges::tick);
	}

	private static void tick(Minecraft client) {
		if (++ticks % TICKS_BETWEEN_LOOKS != 0) return;
		List<Badge> wanted = new ArrayList<>();
		if (Hypixel.featuresOn()) {
			for (OnlineBadges.Wearer wearer : OnlineBadges.look(badge -> true)) wanted.add(wearer.badge());
			Badge viewed = VIEWED.at(ticks);
			if (viewed != null) wanted.add(viewed);
		}
		LoadedPictures.keepOnly(wanted);
	}

	public static Component onNametag(Entity entity, Component nametag) {
		if (nametag == null || !(entity instanceof Player player) || !Hypixel.featuresOn()) return nametag;
		return withBadge(nametag, player.getGameProfile().name(), BadgeOwners.badgeOf(player.getUUID()));
	}

	public static Component onProfile(GameProfile profile, Component name) {
		if (!Hypixel.featuresOn()) return name;
		Badge badge = BadgeOwners.badgeOf(profile.id());
		if (badge != null) VIEWED.saw(badge, ticks);
		return withBadge(name, profile.name(), badge);
	}

	private static Component withBadge(Component shown, String name, Badge badge) {
		if (badge == null || !badge.isReady()) return shown;
		Component withBadge = BadgeText.afterName(shown, name, badge.shown());
		return withBadge == shown ? BadgeText.atEnd(shown, badge.shown()) : withBadge;
	}

	public static Component inTabList(Component entry) {
		if (!Hypixel.featuresOn()) return entry;
		List<OnlineBadges.Wearer> wearers = ONLINE.now();
		if (wearers.isEmpty()) return entry;
		String text = entry.getString();
		for (OnlineBadges.Wearer wearer : wearers) {
			if (!text.contains(wearer.name()) || !wearer.badge().isReady()) continue;
			Component withBadge = BadgeText.afterName(entry, wearer.name(), wearer.badge().shownInTabList());
			if (withBadge != entry) return withBadge;
		}
		return entry;
	}
}
