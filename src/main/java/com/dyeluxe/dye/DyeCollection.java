package com.dyeluxe.dye;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.SafeFile;
import com.dyeluxe.hypixel.Hypixel;
import com.dyeluxe.hypixel.ProfileId;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;
import java.util.Properties;

public final class DyeCollection {
	private static final String FILE = "collection.properties";
	private static final String FILE_HEADING =
			"Dyeluxe: how many of each dye you've dropped on each profile (read from Vincent's dye list, /dyes on SkyBlock)";

	private static final DropCounter COUNTER = new DropCounter();
	private static DyeProfiles profiles = new DyeProfiles();
	private static volatile int version;

	private DyeCollection() {}

	public static int version() {
		return version;
	}

	public static synchronized int dropped(String dye) {
		return profiles.current().dropped(dye);
	}

	public static synchronized boolean menuRead() {
		return profiles.current().menuRead();
	}

	public static void onMessage(Component message) {
		if (!Hypixel.canStore()) return;
		String plain = ChatText.plain(message);
		String profile = ChatText.tooLong(plain) ? null : ProfileId.fromChat(plain);
		if (profile != null) switchTo(profile);
	}

	private static synchronized void switchTo(String profile) {
		if (!profiles.switchTo(profile)) return;
		save();
		NewProfileHint.profileChanged(menuRead());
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
		boolean learned = DyeSources.learn(dye, lore);
		return profiles.current().readInMenu(dye, count) || learned;
	}

	public static synchronized void ownDrop(String dye) {
		if (Hypixel.canStore()) gain(dye, COUNTER.gainFromDrop(dye, System.nanoTime()));
	}

	public static synchronized void helmetResult(String dye, boolean doubled) {
		if (Hypixel.canStore()) gain(dye, COUNTER.gainFromHelmet(dye, doubled, System.nanoTime()));
	}

	private static void gain(String dye, int amount) {
		if (profiles.current().gain(dye, amount)) save();
	}

	public static synchronized void load() {
		Properties saved = SafeFile.load(SafeFile.config(FILE));
		profiles = saved == null ? new DyeProfiles() : DyeProfiles.read(saved);
		version++;
	}

	private static synchronized void save() {
		version++;
		SafeFile.save(SafeFile.config(FILE), profiles.write(), FILE_HEADING);
		DyeSources.save();
	}
}
