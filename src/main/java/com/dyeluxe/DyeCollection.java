package com.dyeluxe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

public final class DyeCollection {
	private static final String FILE = "collection.properties";

	static final Pattern DROPPED = Pattern.compile("You['\u2019]ve (?:dropped|bought): (?<n>[\\d,]+)");

	private static final Map<String, Integer> dropped = new HashMap<>();
	private static boolean menuRead;
	private static volatile int version;

	public static int version() {
		return version;
	}

	private DyeCollection() {}

	public static synchronized int dropped(String dye) {
		return dropped.getOrDefault(dye, -1);
	}

	public static synchronized boolean menuRead() {
		return menuRead;
	}

	public static void onItems(List<ItemStack> items) {
		if (!Hypixel.canStore()) return;
		boolean changed = false;
		for (ItemStack s : items) changed |= read(s);
		if (changed) save();
	}

	public static void onItem(ItemStack s) {
		ItemLore lore = s.get(DataComponents.LORE);
		if (lore != null) onDye(s.getHoverName(), lore.lines());
	}

	static void onDye(Component name, List<Component> lore) {
		if (!Hypixel.canStore()) return;
		if (read(name, lore)) save();
	}

	public static synchronized void ownDrop(String dye) {
		if (!Hypixel.canStore()) return;
		long now = System.nanoTime();
		forgetOld(now);
		long[] d = waiting.remove(dye);
		if (d != null) {
			add(dye, d[0] == 1 ? 2 : 0);
			return;
		}
		recent.put(dye, now);
		add(dye, 1);
	}

	public static synchronized void archfiendDice(String dye, boolean doubled) {
		if (!Hypixel.canStore()) return;
		long now = System.nanoTime();
		forgetOld(now);
		if (recent.remove(dye) != null) {
			add(dye, doubled ? 1 : -1);
			return;
		}
		waiting.put(dye, new long[] {doubled ? 1 : 0, now});
	}

	private static final Map<String, Long> recent = new HashMap<>();
	private static final Map<String, long[]> waiting = new HashMap<>();
	private static final long DICE_WINDOW = 2_000_000_000L;

	private static void forgetOld(long now) {
		recent.values().removeIf(t -> now - t > DICE_WINDOW);
		waiting.values().removeIf(d -> now - d[1] > DICE_WINDOW);
	}

	private static void add(String dye, int n) {
		if (n != 0 && dropped.computeIfPresent(dye, (k, v) -> Math.max(0, v + n)) != null) save();
	}

	private static boolean read(ItemStack s) {
		if (s == null || s.isEmpty()) return false;
		ItemLore lore = s.get(DataComponents.LORE);
		return lore != null && read(s.getHoverName(), lore.lines());
	}

	static synchronized boolean read(Component itemName, List<Component> lore) {
		String name = DyeluxeText.plain(itemName).strip();
		if (!DyeSources.known(name)) return false;
		for (Component line : lore) {
			Matcher m = DROPPED.matcher(DyeluxeText.plain(line));
			if (!m.find()) continue;
			int n;
			try {
				n = Integer.parseInt(m.group("n").replace(",", ""));
			} catch (NumberFormatException e) {
				return false;
			}
			Integer old = dropped.put(name, n);
			boolean first = !menuRead;
			menuRead = true;
			boolean learned = DyeSources.learn(name, lore);
			return learned || first || old == null || old != n;
		}
		return false;
	}

	public static synchronized void load() {
		Properties p = SafeFile.load(SafeFile.config(FILE));
		if (p == null) return;
		dropped.clear();
		version++;
		menuRead = Boolean.parseBoolean(p.getProperty("menuRead", "false"));
		for (String key : p.stringPropertyNames()) {
			if (!key.startsWith("dropped.")) continue;
			try {
				dropped.put(key.substring("dropped.".length()), Integer.parseInt(p.getProperty(key)));
			} catch (NumberFormatException ignored) {
			}
		}
	}

	private static synchronized void save() {
		version++;
		Properties p = new Properties();
		p.setProperty("menuRead", String.valueOf(menuRead));
		for (Map.Entry<String, Integer> e : new TreeMap<>(dropped).entrySet()) p.setProperty("dropped." + e.getKey(), String.valueOf(e.getValue()));
		SafeFile.save(SafeFile.config(FILE), p, "Dyeluxe: how many of each dye you've dropped (read from Vincent's dye list, /dyes on SkyBlock)");
		DyeSources.save();
	}
}
