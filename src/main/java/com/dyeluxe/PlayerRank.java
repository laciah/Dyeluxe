package com.dyeluxe;

import java.nio.file.Files;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.dyeluxe.DyeluxeText.Run;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public final class PlayerRank {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	private static final String RANK_TAG = "\\[(?:[A-Z+]+|\\u12DE)] ";

	private static final String FILE = "rank.json";
	private static final int FILE_VERSION = 2;

	private static volatile List<Run> runs;
	private static volatile String learnedFor;
	private static volatile Instant learnedAt;
	private static volatile String learnedFrom;
	private static boolean borrowed;

	private PlayerRank() {}

	private static final int JOIN_TRIES = 60;
	private static java.lang.ref.WeakReference<Object> session = new java.lang.ref.WeakReference<>(null);
	private static boolean checked;

	public static void init() {
		load();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			var connection = handler.getConnection();
			if (firstJoin(connection)) client.execute(() -> tryTab(connection, 1));
		});
	}

	static boolean firstJoin(Object connection) {
		if (session.get() == connection) return false;
		session = new java.lang.ref.WeakReference<>(connection);
		if (borrowed) giveBack();
		return Hypixel.here() && !checked;
	}

	static void giveBack() {
		borrowed = false;
		checked = false;
		runs = null;
		learnedFor = null;
		learnedAt = null;
		learnedFrom = null;
		load();
	}

	private static void tryTab(net.minecraft.network.Connection connection, int attempt) {
		if (session.get() != connection || !connection.isConnected()) return;
		try {
			Component tab = tabListEntry();
			if (tab != null && learn(tab, "tab list")) return;
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not read rank from tab list", e);
		}
		Minecraft client = Minecraft.getInstance();
		if (attempt < JOIN_TRIES) {
			java.util.concurrent.CompletableFuture.delayedExecutor(500, java.util.concurrent.TimeUnit.MILLISECONDS)
					.execute(() -> client.execute(() -> tryTab(connection, attempt + 1)));
			return;
		}
		LOGGER.info("[Dyeluxe] No rank found after joining");
		if (!isLearned() && client.player != null) DyeluxeText.send(DyeluxeText.prefix().append(Component.literal("Rank not found!")));
	}

	static Component tabListEntry() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.getConnection() == null) return null;
		PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
		if (info == null) return null;
		Component shown = info.getTabListDisplayName();
		if (shown != null) return shown;
		PlayerTeam team = info.getTeam();
		return team == null ? null : PlayerTeam.formatNameForTeam(team, Component.literal(myName()));
	}

	private static String myName() {
		return Minecraft.getInstance().getUser().getName();
	}

	public static boolean isLearned() {
		return runs != null && myName().equals(learnedFor);
	}

	public static Instant learnedAt() { return learnedAt; }
	public static String learnedFrom() { return learnedFrom == null ? "chat" : learnedFrom; }

	public static MutableComponent component() {
		if (!isLearned()) return Component.literal(myName()).withStyle(ChatFormatting.GRAY);

		MutableComponent out = Component.empty();
		for (Run run : runs) {
			Style style = Style.EMPTY.withBold(run.bold());
			if (run.color() != null) {
				TextColor color = TextColor.parseColor(run.color()).result().orElse(null);
				if (color != null) style = style.withColor(color);
			}
			out.append(Component.literal(run.text()).setStyle(style));
		}
		return out;
	}

	static boolean learn(Component message, String from) {
		try {
			Minecraft client = Minecraft.getInstance();
			if (client.player == null) return false;
			if (client.hasSingleplayerServer()) return false;
			if (DyeluxeText.isOwn(DyeluxeText.plain(message))) return false;
			String name = myName();

			List<Run> found = extract(message, name);
			if (found == null) return false;

			boolean changed = !(found.equals(runs) && name.equals(learnedFor));
			learnedAt = Instant.now();
			if (changed) {
				runs = List.copyOf(found);
				learnedFor = name;
				learnedFrom = from;
				if (Hypixel.canStore()) save();
				else borrowed = true;
				LOGGER.info("[Dyeluxe] Learned your rank from {}: {}", from, String.join("", found.stream().map(Run::text).toList()));
			}

			checked = true;
			return true;
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not read rank from {}", from, e);
			return false;
		}
	}

	static List<Run> extract(Component message, String name) {
		List<Run> pieces = DyeluxeText.styledPieces(message);
		StringBuilder full = new StringBuilder();
		for (Run piece : pieces) full.append(piece.text());

		Matcher matcher = Pattern.compile(RANK_TAG + Pattern.quote(name) + "(?![A-Za-z0-9_])").matcher(full);
		return matcher.find() ? merge(slice(pieces, matcher.start(), matcher.end())) : null;
	}

	static List<Run> merge(List<Run> pieces) {
		List<Run> out = new ArrayList<>();
		for (Run piece : pieces) {
			Run last = out.isEmpty() ? null : out.get(out.size() - 1);
			if (last != null && java.util.Objects.equals(last.color(), piece.color()) && last.bold() == piece.bold()) {
				out.set(out.size() - 1, new Run(last.text() + piece.text(), last.color(), last.bold()));
			} else {
				out.add(piece);
			}
		}
		return out;
	}

	static List<Run> slice(List<Run> pieces, int start, int end) {
		List<Run> out = new ArrayList<>();
		int pos = 0;
		for (Run piece : pieces) {
			int from = Math.max(start, pos);
			int to = Math.min(end, pos + piece.text().length());
			if (from < to) out.add(new Run(piece.text().substring(from - pos, to - pos), piece.color(), piece.bold()));
			pos += piece.text().length();
		}
		return out;
	}

	private static void load() {
		try {
			var file = SafeFile.config(FILE);
			if (!Files.exists(file)) return;
			JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			if (!root.has("version") || root.get("version").getAsInt() != FILE_VERSION) return;
			List<Run> loaded = new ArrayList<>();
			for (JsonElement element : root.getAsJsonArray("runs")) {
				JsonObject run = element.getAsJsonObject();
				loaded.add(new Run(run.get("text").getAsString(),
						run.has("color") ? run.get("color").getAsString() : null,
						run.get("bold").getAsBoolean()));
			}
			runs = List.copyOf(merge(loaded));
			learnedFor = root.get("player").getAsString();
			learnedAt = Instant.parse(root.get("learnedAt").getAsString());
			learnedFrom = root.has("learnedFrom") ? root.get("learnedFrom").getAsString() : "chat";
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", FILE, e);
		}
	}

	private static void save() {
		JsonObject root = new JsonObject();
		root.addProperty("version", FILE_VERSION);
		root.addProperty("player", learnedFor);
		root.addProperty("learnedAt", learnedAt.toString());
		root.addProperty("learnedFrom", learnedFrom);
		JsonArray list = new JsonArray();
		for (Run run : runs) {
			JsonObject obj = new JsonObject();
			obj.addProperty("text", run.text());
			if (run.color() != null) obj.addProperty("color", run.color());
			obj.addProperty("bold", run.bold());
			list.add(obj);
		}
		root.add("runs", list);
		try {
			SafeFile.write(SafeFile.config(FILE), new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not save {}", FILE, e);
		}
	}
}
