package com.dyeluxe.gui.tab;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public enum Tab {
	COMPENDIUM(TabGroup.DYES, "Compendium", "item/book"),
	EFFECTS(TabGroup.DYES, "Effects", "item/nether_star"),
	SLAYERS(TabGroup.COMBAT, "Slayers", "item/iron_sword"),
	DUNGEONS(TabGroup.COMBAT, "Dungeons", "item/bow"),
	DROPS(TabGroup.OTHER, "Drops", null),
	MINING(TabGroup.OTHER, "Mining", "item/stone_pickaxe"),
	FARMING(TabGroup.OTHER, "Farming", "item/golden_hoe"),
	SETTINGS(null, "Settings", "block/redstone_torch");

	public static final List<Tab> ALL = List.of(values());

	final TabGroup group;
	final Component label;
	final Identifier icon;

	Tab(TabGroup group, String label, String icon) {
		this.group = group;
		this.label = Component.literal(label);
		this.icon = icon == null ? null : Identifier.fromNamespaceAndPath("minecraft", "textures/" + icon + ".png");
	}
}
