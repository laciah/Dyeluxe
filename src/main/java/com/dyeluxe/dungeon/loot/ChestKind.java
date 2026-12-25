package com.dyeluxe.dungeon.loot;

public enum ChestKind {
	OBSIDIAN("Obsidian"), BEDROCK("Bedrock");

	private final String label;

	ChestKind(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public static ChestKind named(String text) {
		String name = text.strip();
		for (ChestKind kind : values()) {
			if (name.equals(kind.label) || name.equals(kind.label + " Chest")) return kind;
		}
		return null;
	}
}
