package com.dyeluxe.hypixel;

import com.dyeluxe.config.Settings;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Hypixel {
	public enum Place { ELSEWHERE, LIVE, ALPHA }

	private static final Pattern PORT = Pattern.compile(":\\d*$");
	private static final Pattern LAST_DOT = Pattern.compile("\\.$");
	private static final Pattern HYPIXEL_HOST = Pattern.compile("(?:[a-z0-9-]+\\.)*hypixel\\.(?:net|io)");

	private static volatile Place place = Place.ELSEWHERE;

	private Hypixel() {}

	public static void init() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> set(placeNow(client)));
	}

	public static boolean here() {
		return place != Place.ELSEWHERE;
	}

	public static boolean canStore() {
		return place == Place.LIVE;
	}

	public static boolean featuresOn() {
		return here() || Settings.workOutside();
	}

	public static void set(Place now) {
		place = now;
	}

	private static Place placeNow(Minecraft client) {
		ServerData server = client.getCurrentServer();
		return server == null || client.hasSingleplayerServer() ? Place.ELSEWHERE : placeOf(server.ip);
	}

	static Place placeOf(String address) {
		if (address == null) return Place.ELSEWHERE;
		String host = PORT.matcher(address.strip().toLowerCase(Locale.ROOT)).replaceFirst("");
		host = LAST_DOT.matcher(host).replaceFirst("");
		if (!HYPIXEL_HOST.matcher(host).matches()) return Place.ELSEWHERE;
		return Arrays.asList(host.split("\\.")).contains("alpha") ? Place.ALPHA : Place.LIVE;
	}
}
