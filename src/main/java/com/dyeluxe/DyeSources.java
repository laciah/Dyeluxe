package com.dyeluxe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

final class DyeSources {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	record Para(Component text, boolean gap) {}

	private static final int GREY = 0xAAAAAA;
	private static final Map<String, String> TEXT = new HashMap<>();
	private static final List<String> NAMES;
	private static final Map<String, String> LEARNED = new TreeMap<>();
	private static final Map<String, List<Component>> CACHE = new HashMap<>();
	private static final Map<String, List<Para>> PAGES = new HashMap<>();

	private static final Set<String> BOUGHT = Set.of("Bingo Blue Dye", "Chocolate Dye", "Dark Purple Dye", "Pure Black Dye", "Pure White Dye");
	private static final Map<String, Set<String>> GROUPS = new LinkedHashMap<>();
	static final String OTHER = "Other";

	private static final Pattern HIDDEN = Pattern.compile("^(?:Hex #|Global |You['\u2019]ve |Click to )");
	private static final Pattern BOOST = Pattern.compile("^This dye is [\\d.,]+x as common during");
	private static final Pattern BOOSTED = Pattern.compile("^\\s*1/([\\d.,]+)([kKmMbB]?)\\s+1/[\\d.,]+[kKmMbB]?(?=\\s)");
	private static final Pattern CHANCE = Pattern.compile("% chance$");
	private static final Pattern NEW_PARA = Pattern.compile("^(?:1/|[\\d.]+%)");

	static {
		GROUPS.put("Slayers", Set.of("Brick Red Dye", "Byzantium Dye", "Celeste Dye", "Flame Dye", "Matcha Dye", "Sangria Dye"));
		GROUPS.put("Dungeons", Set.of("Livid Dye", "Necron Dye", "Secret Dye"));
		GROUPS.put("Diana", Set.of("Mythological Dye"));
		GROUPS.put("Fishing", Set.of("Aquamarine Dye", "Carmine Dye", "Iceberg Dye", "Midnight Dye", "Treasure Dye"));
		GROUPS.put("Garden", Set.of("Brass Dye", "Dung Dye", "Wild Strawberry Dye"));
		GROUPS.put("Mining", Set.of("Fossil Dye", "Frostbitten Dye", "Jade Dye", "Nyanza Dye"));
		GROUPS.put("Bought", BOUGHT);
		readBundled();
		List<String> names = new ArrayList<>(TEXT.keySet());
		names.sort(String::compareToIgnoreCase);
		NAMES = List.copyOf(names);
	}

	private DyeSources() {}

	private static void readBundled() {
		try (InputStream in = DyeSources.class.getResourceAsStream("/assets/dyeluxe/dyes.txt")) {
			if (in == null) return;
			BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String name = null, line;
			List<String> lines = new ArrayList<>();
			while ((line = r.readLine()) != null) {
				if (line.startsWith("=== ")) {
					if (name != null) TEXT.put(name, String.join("\n", lines));
					name = line.substring(4).strip();
					lines.clear();
				} else {
					lines.add(line);
				}
			}
			if (name != null) TEXT.put(name, String.join("\n", lines));
		} catch (IOException e) {
			LOGGER.warn("[Dyeluxe] Could not read the dye texts", e);
		}
	}

	static List<String> names() {
		return NAMES;
	}

	static List<String> groups() {
		List<String> all = new ArrayList<>(GROUPS.keySet());
		all.add(OTHER);
		return all;
	}

	static String group(String dye) {
		for (Map.Entry<String, Set<String>> e : GROUPS.entrySet()) if (e.getValue().contains(dye)) return e.getKey();
		return OTHER;
	}

	static boolean bought(String dye) {
		return BOUGHT.contains(dye);
	}

	static synchronized List<Component> get(String dye) {
		return CACHE.computeIfAbsent(dye, d -> {
			String t = TEXT.get(d);
			if (t == null) return List.of();
			List<Component> lines = new ArrayList<>();
			for (String line : t.split("\n")) {
				if (line.isBlank()) break;
				lines.add(parse(line));
			}
			return List.copyOf(lines);
		});
	}

	static synchronized List<Para> page(String dye) {
		return PAGES.computeIfAbsent(dye, d -> {
			String t = TEXT.get(d);
			if (t == null) return List.of();
			List<Para> out = new ArrayList<>();
			StringBuilder cur = null;
			boolean gap = false, curGap = false;
			for (String raw : t.split("\n")) {
				String line = raw.stripTrailing();
				if (line.isBlank()) {
					if (cur != null) out.add(new Para(parse(cur.toString()), curGap));
					cur = null;
					gap = true;
					continue;
				}
				if (cur != null && NEW_PARA.matcher(bare(line)).find()) {
					out.add(new Para(parse(cur.toString()), curGap));
					cur = null;
				}
				if (cur == null) {
					cur = new StringBuilder(line);
					curGap = gap && !out.isEmpty();
					gap = false;
				} else {
					cur.append(' ').append(line);
				}
			}
			if (cur != null) out.add(new Para(parse(cur.toString()), curGap));
			return List.copyOf(out);
		});
	}

	private static String bare(String markup) {
		return markup.replaceAll("\\{[0-9A-F]*\\*?\\}", "").strip();
	}

	static synchronized boolean learn(String dye, List<Component> lore) {
		List<String> out = new ArrayList<>();
		boolean skip = false;
		String normal = null;
		for (Component c : lore) {
			String plain = DyeluxeText.plain(c), p = plain.strip();
			if (p.startsWith("Click to ") && !p.contains("collapse") && TEXT.containsKey(dye)) return false;
			if (p.isEmpty()) {
				skip = false;
				if (!out.isEmpty() && !out.getLast().isEmpty()) out.add("");
				continue;
			}
			if (BOOST.matcher(p).find()) skip = true;
			if (skip || HIDDEN.matcher(p).find()) continue;
			if (normal != null && CHANCE.matcher(p).find()) {
				out.add("{555555}" + normal + "% chance");
				continue;
			}
			Matcher m = BOOSTED.matcher(plain);
			if (m.find()) {
				normal = percent(m.group(1), m.group(2));
				out.add("{55FF55}1{AAAAAA}/{55FF55}" + m.group(1) + m.group(2) + markup(c, m.end()));
			} else {
				out.add(markup(c, 0));
			}
		}
		while (!out.isEmpty() && out.getLast().isEmpty()) out.removeLast();
		if (out.isEmpty()) return false;
		String text = String.join("\n", out);
		if (text.equals(TEXT.get(dye))) return false;
		TEXT.put(dye, text);
		LEARNED.put(dye, text);
		CACHE.remove(dye);
		PAGES.remove(dye);
		save();
		return true;
	}

	private static String percent(String number, String unit) {
		try {
			BigDecimal n = new BigDecimal(number.replace(",", ""));
			n = n.movePointRight(switch (unit.toLowerCase(java.util.Locale.ROOT)) {
				case "k" -> 3;
				case "m" -> 6;
				case "b" -> 9;
				default -> 0;
			});
			if (n.signum() <= 0) return null;
			return new BigDecimal(100).divide(n, new MathContext(3, RoundingMode.HALF_UP)).stripTrailingZeros().toPlainString();
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static String markup(Component line, int skip) {
		StringBuilder out = new StringBuilder();
		for (DyeluxeText.Run run : DyeluxeText.styledPieces(line)) {
			String t = run.text();
			if (skip > 0) {
				int cut = Math.min(skip, t.length());
				skip -= cut;
				t = t.substring(cut);
				if (t.isEmpty()) continue;
			}
			int rgb = run.color() == null ? GREY : TextColor.parseColor(run.color()).result().map(TextColor::getValue).orElse(GREY);
			out.append(String.format("{%06X%s}", rgb & 0xFFFFFF, run.bold() ? "*" : "")).append(t.replace('{', '(').replace('}', ')'));
		}
		return out.toString();
	}

	private static Component parse(String line) {
		MutableComponent out = Component.empty();
		int color = GREY, i = 0;
		boolean bold = false;
		while (i < line.length()) {
			int open = line.indexOf('{', i);
			int end = open < 0 ? line.length() : open;
			if (end > i) out.append(Component.literal(line.substring(i, end)).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color)).withBold(bold)));
			if (open < 0) break;
			int close = line.indexOf('}', open);
			if (close < 0) break;
			String tag = line.substring(open + 1, close);
			bold = tag.endsWith("*");
			String hex = bold ? tag.substring(0, tag.length() - 1) : tag;
			try {
				color = hex.isEmpty() ? GREY : Integer.parseInt(hex, 16);
			} catch (NumberFormatException e) {
				color = GREY;
			}
			i = close + 1;
		}
		return out;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("dyeluxe").resolve("odds.properties");
	}

	static synchronized void load() {
		Path file = file();
		if (!Files.exists(file)) return;
		Properties p = new Properties();
		try (Reader in = Files.newBufferedReader(file)) {
			p.load(in);
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", file, e);
			return;
		}
		for (String dye : p.stringPropertyNames()) {
			String t = p.getProperty(dye);
			if (t.isBlank()) continue;
			TEXT.put(dye, t);
			LEARNED.put(dye, t);
		}
		CACHE.clear();
		PAGES.clear();
	}

	private static void save() {
		Properties p = new Properties();
		p.putAll(LEARNED);
		try {
			Files.createDirectories(file().getParent());
			Path tmp = file().resolveSibling(file().getFileName() + ".tmp");
			try (Writer out = Files.newBufferedWriter(tmp)) {
				p.store(out, "Dyeluxe: how to get each dye (read from Vincent's dye list, /dyes on SkyBlock)");
			}
			Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.warn("[Dyeluxe] Could not save {}", file(), e);
		}
	}
}
