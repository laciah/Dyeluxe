package com.dyeluxe.gui.tab;

import net.minecraft.network.chat.Component;

import java.util.List;

enum TabGroup {
	DYES("Dyes"),
	BOSSES("Bosses"),
	SKILLS("Skills");

	static final List<TabGroup> ALL = List.of(values());

	final Component label;

	TabGroup(String label) {
		this.label = Component.literal(label);
	}

	Tab firstTab() {
		return Tab.ALL.stream().filter(tab -> tab.group == this).findFirst().orElseThrow();
	}
}
