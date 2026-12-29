package com.dyeluxe.badge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class BadgeListReader {
	private BadgeListReader() {}

	static Map<UUID, Badge> read(String json, Map<String, Badge> uploaded) throws IOException {
		Map<UUID, Badge> owners = new HashMap<>();
		for (Map.Entry<String, JsonElement> entry : object(json).entrySet()) {
			UUID player = playerOf(entry.getKey());
			Badge badge = badgeOf(entry.getValue(), uploaded);
			if (player != null && badge != null) owners.put(player, badge);
		}
		return Map.copyOf(owners);
	}

	static Set<String> uploadedNames(String json) throws IOException {
		Set<String> names = new HashSet<>();
		for (JsonElement value : object(json).asMap().values()) {
			String name = textOf(value);
			if (!name.isEmpty()) names.add(name);
		}
		return names;
	}

	private static JsonObject object(String json) throws IOException {
		try {
			JsonElement list = JsonParser.parseString(json);
			if (list.isJsonObject()) return list.getAsJsonObject();
		} catch (JsonParseException error) {
			throw new IOException("badge list is broken", error);
		}
		throw new IOException("badge list is not a list of players");
	}

	private static UUID playerOf(String text) {
		try {
			return UUID.fromString(text);
		} catch (IllegalArgumentException notAPlayer) {
			return null;
		}
	}

	private static Badge badgeOf(JsonElement value, Map<String, Badge> uploaded) {
		if (value.isJsonObject()) return textBadge(value.getAsJsonObject());
		return uploaded.get(textOf(value));
	}

	private static Badge textBadge(JsonObject badge) {
		TextBadge.Look look = new TextBadge.Look(
				isOn(badge, "bold"), isOn(badge, "italic"), isOn(badge, "underline"), isOn(badge, "strikethrough"));
		return TextBadge.of(textOf(badge.get("text")), textOf(badge.get("colour")), look);
	}

	private static String textOf(JsonElement value) {
		boolean isText = value instanceof JsonPrimitive primitive && primitive.isString();
		return isText ? value.getAsString() : "";
	}

	private static boolean isOn(JsonObject badge, String look) {
		return badge.get(look) instanceof JsonPrimitive value && value.isBoolean() && value.getAsBoolean();
	}
}
