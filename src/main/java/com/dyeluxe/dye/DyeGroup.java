package com.dyeluxe.dye;

enum DyeGroup {
	SLAYERS("Slayers"),
	DUNGEONS("Dungeons"),
	FISHING("Fishing"),
	GARDEN("Garden"),
	MINING("Mining"),
	BOUGHT("Bought"),
	OTHER("Other");

	final String label;

	DyeGroup(String label) {
		this.label = label;
	}

	static DyeGroup named(String label) {
		for (DyeGroup group : values()) {
			if (group.label.equals(label)) return group;
		}
		return OTHER;
	}
}
