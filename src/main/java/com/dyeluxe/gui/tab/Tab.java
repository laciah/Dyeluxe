package com.dyeluxe.gui.tab;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public enum Tab {
	COMPENDIUM(TabGroup.DYES, "Compendium", "item/book"),
	EFFECTS(TabGroup.DYES, "Effects", "item/nether_star"),
	SLAYERS(TabGroup.BOSSES, "Slayers", null),
	DUNGEONS(TabGroup.BOSSES, "Dungeons", null),
	KUUDRA(TabGroup.BOSSES, "Kuudra", null),
	COMBAT(TabGroup.SKILLS, "Combat", "item/iron_sword"),
	FARMING(TabGroup.SKILLS, "Farming", "item/golden_hoe"),
	FISHING(TabGroup.SKILLS, "Fishing", "item/fishing_rod"),
	MINING(TabGroup.SKILLS, "Mining", "item/stone_pickaxe"),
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
