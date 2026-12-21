package com.dyeluxe;

import java.nio.file.Files;
import java.nio.file.Path;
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
import net.fabricmc.loader.api.FabricLoader;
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

	private static final int FILE_VERSION = 2;

	private static volatile List<Run> runs;
	private static volatile String learnedFor;
	private static volatile Instant learnedAt;
	private static volatile String learnedFrom;
	private static boolean sessionReported;
	private static volatile Component pendingReport;

	private PlayerRank() {}

	private static final int JOIN_TRIES = 60;
	private static int joinId;

	public static void init() {
		load();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			var server = client.getCurrentServer();
			if (server == null || !server.ip.toLowerCase(java.util.Locale.ROOT).contains("hypixel")) return;
			sessionReported = false;
			int id = ++joinId;
			client.execute(() -> tryTab(id, 1));
		});
	}

	private static void tryTab(int id, int attempt) {
		if (id != joinId) return;
		Minecraft client = Minecraft.getInstance();
		if (client.getConnection() == null) return;
		boolean found = false;
		try {
			Component tab = tabListEntry();
			found = tab != null && learn(tab, "tab list");
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not read rank from tab list", e);
		}
		if (!found && attempt < JOIN_TRIES) {
			java.util.concurrent.CompletableFuture.delayedExecutor(500, java.util.concurrent.TimeUnit.MILLISECONDS)
					.execute(() -> client.execute(() -> tryTab(id, attempt + 1)));
			return;
		}
		if (!found && !sessionReported) pendingReport = notFoundReport();
		Component report = pendingReport;
		pendingReport = null;
		if (report != null && client.player != null) DyeluxeText.send(report);
	}

	public static void scanTabAndNametag() {
		try {
			Component tab = tabListEntry();
			if (tab != null && learn(tab, "tab list")) return;

			Component nametag = nametag();
			if (nametag != null) learn(nametag, "nametag");
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not read rank from tab list", e);
		} finally {
			pendingReport = null;
		}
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

	static Component nametag() {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) return null;
		PlayerTeam team = client.level.getScoreboard().getPlayersTeam(myName());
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
				save();
				LOGGER.info("[Dyeluxe] Learned your rank from {}: {}", from, String.join("", found.stream().map(Run::text).toList()));
			}

			if (!sessionReported || changed) {
				if (DyeluxeSettings.devMode()) pendingReport = detectedReport(from, changed && sessionReported);
				sessionReported = true;
			}
			return true;
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not read rank from {}", from, e);
			return false;
		}
	}

	private static MutableComponent prefix() {
		return DyeluxeText.prefix();
	}

	private static Component detectedReport(String from, boolean changed) {
		return prefix()
				.append(Component.literal(changed ? "Rank changed (" + from + "): " : "Rank detected (" + from + "): "))
				.append(component())
				.append(Component.literal("  " + describe()).withStyle(ChatFormatting.GRAY));
	}

	public static String sourcesDebug() {
		Component tab = tabListEntry();
		Component tag = nametag();
		return "tab list: " + (tab == null ? "(none)" : "\"" + DyeluxeText.plain(tab) + "\"")
				+ " | nametag: " + (tag == null ? "(no team)" : "\"" + DyeluxeText.plain(tag) + "\"");
	}

	private static boolean toldNoRank;

	private static Component notFoundReport() {
		LOGGER.info("[Dyeluxe] No rank found after joining. {}", sourcesDebug());
		if (!DyeluxeSettings.devMode()) {
			if (isLearned() || toldNoRank || Minecraft.getInstance().hasSingleplayerServer()) return null;
			toldNoRank = true;
		}
		if (isLearned()) {
			return prefix().append(Component.literal("Rank not shown on this server, using the one last seen in your " + learnedFrom() + ": ").withStyle(ChatFormatting.GRAY))
					.append(component()).append(Component.literal("  " + describe()).withStyle(ChatFormatting.GRAY));
		}
		return prefix().append(Component.literal("No rank found yet. It's read from your tab list when you join Hypixel."));
	}

	public static String describe() {
		return isLearned() ? describe(runs) : "no rank";
	}

	static String describe(List<Run> runs) {
		String text = String.join("", runs.stream().map(Run::text).toList());
		int open = text.indexOf('['), close = text.indexOf(']');
		String rank = open >= 0 && close > open ? text.substring(open + 1, close) : "?";
		if (rank.equals("ዞ")) rank = "ዞ (Hypixel Staff)";

		String plusColor = null;
		for (Run run : runs) {
			if (run.text().contains("+")) { plusColor = colorName(run.color()); break; }
		}
		String nameColor = colorName(runs.get(runs.size() - 1).color());

		return "rank " + rank
				+ (plusColor != null ? ", + colour " + plusColor : "")
				+ ", name colour " + nameColor;
	}

	private static String colorName(String color) {
		return color == null ? "default" : color.replace('_', ' ');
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

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("dyeluxe").resolve("rank.json");
	}

	private static void load() {
		try {
			if (!Files.exists(file())) return;
			JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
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
			LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", file(), e);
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
			Files.createDirectories(file().getParent());
			Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not save {}", file(), e);
		}
	}
}
