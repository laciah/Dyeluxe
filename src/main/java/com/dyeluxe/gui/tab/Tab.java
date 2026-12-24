package com.dyeluxe.gui.tab;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public enum Tab {
	COMPENDIUM("Compendium", "item/book"),
	EFFECTS("Effects", "item/nether_star"),
	SLAYERS("Slayers", "item/iron_sword"),
	DUNGEONS("Dungeons", "item/bow"),
	EXTRAS("Extras", "item/firework_rocket"),
	SETTINGS("Settings", "block/redstone_torch");

	public static final List<Tab> ALL = List.of(values());

	final Component label;
	final Identifier icon;

	Tab(String label, String icon) {
		this.label = Component.literal(label);
		this.icon = Identifier.fromNamespaceAndPath("minecraft", "textures/" + icon + ".png");
	}
}
