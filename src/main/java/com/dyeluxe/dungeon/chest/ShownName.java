package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ShownName {
	private static final String BOOK = "Enchanted Book";
	private static final Pattern BOOK_WITH_ENCHANTMENT = Pattern.compile(BOOK + " \\((.+)\\)");
	private static final Pattern AMOUNT = Pattern.compile(" x\\d+$");

	private ShownName() {}

	static String of(ItemStack stack) {
		List<Component> lore = stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines();
		return of(ChatText.plain(stack.getHoverName()), lore.stream().map(ChatText::plain).toList());
	}

	static String of(String name, List<String> lore) {
		String shown = AMOUNT.matcher(name.strip()).replaceFirst("");
		Matcher book = BOOK_WITH_ENCHANTMENT.matcher(shown);
		if (book.matches()) return book.group(1).strip();
		if (!shown.equals(BOOK)) return shown;
		return lore.stream().map(String::strip).filter(line -> !line.isEmpty()).findFirst().orElse(shown);
	}
}
