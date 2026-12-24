package com.dyeluxe.hypixel;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.chat.TextPiece;
import com.dyeluxe.config.SafeFile;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

final class RankFile {
	private static final String FILE = "rank.json";
	private static final int VERSION = 2;

	private RankFile() {}

	static LearnedRank load() {
		LearnedRank rank = null;
		try {
			Path file = SafeFile.config(FILE);
			if (!Files.exists(file)) return null;
			JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			if (!root.has("version") || root.get("version").getAsInt() != VERSION) return null;
			List<TextPiece> pieces = readPieces(root.getAsJsonArray("runs"));
			rank = new LearnedRank(root.get("player").getAsString(), pieces, null, LearnedRank.UNKNOWN_SOURCE);
			Instant seenAt = Instant.parse(root.get("learnedAt").getAsString());
			rank = rank.seen(seenAt, root.has("learnedFrom") ? root.get("learnedFrom").getAsString() : LearnedRank.UNKNOWN_SOURCE);
		} catch (Exception error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", FILE, error);
		}
		return rank;
	}

	private static List<TextPiece> readPieces(JsonArray list) {
		List<TextPiece> pieces = new ArrayList<>();
		for (JsonElement element : list) {
			JsonObject entry = element.getAsJsonObject();
			pieces.add(new TextPiece(entry.get("text").getAsString(),
					entry.has("color") ? entry.get("color").getAsString() : null,
					entry.get("bold").getAsBoolean()));
		}
		return List.copyOf(RankText.merge(pieces));
	}

	static void save(LearnedRank rank) {
		JsonObject root = new JsonObject();
		root.addProperty("version", VERSION);
		root.addProperty("player", rank.player());
		root.addProperty("learnedAt", rank.seenAt().toString());
		root.addProperty("learnedFrom", rank.source());
		root.add("runs", writePieces(rank.pieces()));
		try {
			SafeFile.write(SafeFile.config(FILE), new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not save {}", FILE, error);
		}
	}

	private static JsonArray writePieces(List<TextPiece> pieces) {
		JsonArray list = new JsonArray();
		for (TextPiece piece : pieces) {
			JsonObject entry = new JsonObject();
			entry.addProperty("text", piece.text());
			if (piece.colour() != null) entry.addProperty("color", piece.colour());
			entry.addProperty("bold", piece.bold());
			list.add(entry);
		}
		return list;
	}
}
