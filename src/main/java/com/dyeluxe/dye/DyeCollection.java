package com.dyeluxe.dye;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.SafeFile;
import com.dyeluxe.hypixel.Hypixel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

public final class DyeCollection {
	private static final String FILE = "collection.properties";
	private static final String FILE_HEADING =
			"Dyeluxe: how many of each dye you've dropped (read from Vincent's dye list, /dyes on SkyBlock)";
	private static final String MENU_READ = "menuRead";
	private static final String DROPPED = "dropped.";

	private static final Map<String, Integer> COUNTS = new HashMap<>();
	private static final DropCounter COUNTER = new DropCounter();
	private static boolean menuRead;
	private static volatile int version;

	private DyeCollection() {}

	public static int version() {
		return version;
	}

	public static synchronized int dropped(String dye) {
		return COUNTS.getOrDefault(dye, -1);
	}

	public static synchronized boolean menuRead() {
		return menuRead;
	}

	public static void onItems(List<ItemStack> items) {
		if (!Hypixel.canStore()) return;
		boolean changed = false;
		for (ItemStack item : items) changed |= read(item);
		if (changed) save();
	}

	public static void onItem(ItemStack item) {
		ItemLore lore = loreOf(item);
		if (lore != null) onDye(item.getHoverName(), lore.lines());
	}

	public static void onDye(Component name, List<Component> lore) {
		if (Hypixel.canStore() && read(name, lore)) save();
	}

	private static boolean read(ItemStack item) {
		ItemLore lore = loreOf(item);
		return lore != null && read(item.getHoverName(), lore.lines());
	}

	private static ItemLore loreOf(ItemStack item) {
		return item == null || item.isEmpty() ? null : item.get(DataComponents.LORE);
	}

	private static synchronized boolean read(Component itemName, List<Component> lore) {
		String dye = ChatText.plain(itemName).strip();
		if (!Dyes.counted(dye)) return false;
		int count = VincentLore.count(lore);
		if (count == VincentLore.NO_COUNT) return false;
		Integer before = COUNTS.put(dye, count);
		boolean first = !menuRead;
		menuRead = true;
		boolean learned = DyeSources.learn(dye, lore);
		return learned || first || before == null || before != count;
	}

	public static synchronized void ownDrop(String dye) {
		if (Hypixel.canStore()) add(dye, COUNTER.gainFromDrop(dye, System.nanoTime()));
	}

	public static synchronized void helmetResult(String dye, boolean doubled) {
		if (Hypixel.canStore()) add(dye, COUNTER.gainFromHelmet(dye, doubled, System.nanoTime()));
	}

	private static void add(String dye, int gain) {
		if (gain != 0 && COUNTS.computeIfPresent(dye, (name, count) -> Math.max(0, count + gain)) != null) save();
	}

	public static synchronized void load() {
		Properties saved = SafeFile.load(SafeFile.config(FILE));
		if (saved == null) return;
		COUNTS.clear();
		version++;
		menuRead = Boolean.parseBoolean(saved.getProperty(MENU_READ, "false"));
		for (String key : saved.stringPropertyNames()) {
			if (!key.startsWith(DROPPED)) continue;
			String dye = key.substring(DROPPED.length());
			if (Dyes.displayOnly(dye)) continue;
			try {
				COUNTS.put(dye, Integer.parseInt(saved.getProperty(key)));
			} catch (NumberFormatException ignored) {
			}
		}
	}

	private static synchronized void save() {
		version++;
		Properties counts = new Properties();
		counts.setProperty(MENU_READ, String.valueOf(menuRead));
		new TreeMap<>(COUNTS).forEach((dye, count) -> counts.setProperty(DROPPED + dye, String.valueOf(count)));
		SafeFile.save(SafeFile.config(FILE), counts, FILE_HEADING);
		DyeSources.save();
	}
}
