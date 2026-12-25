package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dungeon.loot.ChestKind;
import com.dyeluxe.dungeon.loot.Floor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class CroesusTooltip {
	private static final String ALREADY_OPENED = "Already opened!";

	private CroesusTooltip() {}

	public static List<Component> hideLoot(Component screenTitle, ItemStack chest, List<Component> lines) {
		if (!CaseOpening.onInCroesus() || !chest.is(Items.PLAYER_HEAD)) return lines;
		if (ChestKind.named(ChatText.plain(chest.getHoverName())) == null) return lines;
		if (!Floor.isCroesusRun(ChatText.plain(screenTitle))) return lines;
		return withoutLoot(lines);
	}

	static List<Component> withoutLoot(List<Component> lines) {
		List<String> texts = lines.stream().map(line -> ChatText.plain(line).strip()).toList();
		boolean hasSecretLoot = texts.contains(HiddenChestText.CONTENTS) && !texts.contains(ALREADY_OPENED);
		return hasSecretLoot ? HiddenChestText.of(lines) : lines;
	}
}
