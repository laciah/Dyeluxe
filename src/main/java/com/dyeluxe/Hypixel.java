package com.dyeluxe;

import java.util.Arrays;
import java.util.Locale;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

final class Hypixel {
	enum Place { ELSEWHERE, LIVE, ALPHA }

	private static volatile Place place = Place.ELSEWHERE;

	private Hypixel() {}

	static void init() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			var server = client.getCurrentServer();
			set(server == null || client.hasSingleplayerServer() ? Place.ELSEWHERE : placeOf(server.ip));
		});
	}

	static boolean here() {
		return place != Place.ELSEWHERE;
	}

	static boolean canStore() {
		return place == Place.LIVE;
	}

	static boolean featuresOn() {
		return here() || DyeluxeSettings.workOutside();
	}

	static void set(Place now) {
		place = now;
	}

	static Place placeOf(String address) {
		if (address == null) return Place.ELSEWHERE;
		String host = address.strip().toLowerCase(Locale.ROOT).replaceFirst(":\\d*$", "").replaceFirst("\\.$", "");
		if (!host.matches("(?:[a-z0-9-]+\\.)*hypixel\\.(?:net|io)")) return Place.ELSEWHERE;
		return Arrays.asList(host.split("\\.")).contains("alpha") ? Place.ALPHA : Place.LIVE;
	}
}
