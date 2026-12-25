package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dungeon.loot.Floor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class CroesusRun {
	private static final Pattern MENU_TITLE = Pattern.compile("(?:\\(\\d+/\\d+\\) )?Croesus");
	private static final String NORMAL_RUN = "The Catacombs";
	private static final String MASTER_MODE_RUN = "Master Mode The Catacombs";

	private static Floor lastClicked;

	private CroesusRun() {}

	public static void onClick(Component menuTitle, ItemStack clicked) {
		List<Component> lines = clicked.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines();
		onClick(ChatText.plain(menuTitle), ChatText.plain(clicked.getHoverName()), lines.stream().map(ChatText::plain).toList());
	}

	static void onMenuOpened(String title) {
		if (isCroesusMenu(title)) forget();
	}

	static void onClick(String menuTitle, String name, List<String> lines) {
		if (!isCroesusMenu(menuTitle)) return;
		boolean masterMode = name.strip().equals(MASTER_MODE_RUN);
		if (masterMode || name.strip().equals(NORMAL_RUN)) lastClicked = floorIn(lines, masterMode);
	}

	private static boolean isCroesusMenu(String title) {
		return MENU_TITLE.matcher(title.strip()).matches();
	}

	private static Floor floorIn(List<String> lines, boolean masterMode) {
		return lines.stream().map(line -> Floor.withFullName(line, masterMode)).filter(Objects::nonNull).findFirst().orElse(null);
	}

	static Floor lastClicked() {
		return lastClicked;
	}

	static void forget() {
		lastClicked = null;
	}
}
