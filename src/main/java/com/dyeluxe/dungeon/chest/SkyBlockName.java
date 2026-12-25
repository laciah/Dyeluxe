package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SkyBlockName {
	private static final String BOOK = "ENCHANTED_BOOK";
	private static final String PET = "PET";
	private static final String SHARD = "ATTRIBUTE_SHARD";
	private static final String SHINY = "SHINY_";
	private static final Set<String> SHINY_NAMES = Set.of("Shiny Necron's Handle", "Shiny Wither Helmet",
			"Shiny Wither Chestplate", "Shiny Wither Leggings", "Shiny Wither Boots");
	private static final Pattern PET_TYPE = Pattern.compile("\"type\"\\s*:\\s*\"(\\w+)\"");
	private static final Pattern AMOUNT = Pattern.compile(" x\\d+$");

	private SkyBlockName() {}

	static String of(ItemStack stack) {
		CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		return of(tag, ChatText.plain(stack.getHoverName()));
	}

	static String of(CompoundTag tag, String shownName) {
		String id = tag.getStringOr("id", "");
		if (id.equals(BOOK)) return enchantment(tag);
		if (id.equals(PET)) return pet(tag);
		if (id.isEmpty() || id.startsWith(SHARD)) return withoutAmount(shownName);
		return isShiny(tag, shownName) ? SHINY + id : id;
	}

	private static boolean isShiny(CompoundTag tag, String shownName) {
		return tag.getBooleanOr("is_shiny", false) || SHINY_NAMES.contains(shownName.strip());
	}

	private static String enchantment(CompoundTag tag) {
		Set<String> enchantments = tag.getCompoundOrEmpty("enchantments").keySet();
		return enchantments.isEmpty() ? BOOK : enchantments.iterator().next();
	}

	private static String pet(CompoundTag tag) {
		Matcher type = PET_TYPE.matcher(tag.getStringOr("petInfo", ""));
		return type.find() ? type.group(1) + "_" + PET : PET;
	}

	private static String withoutAmount(String shownName) {
		return AMOUNT.matcher(shownName.strip()).replaceFirst("").replace(' ', '_');
	}
}
