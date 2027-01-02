package com.dyeluxe.dungeon.loot;

public enum ChestKind {
	OBSIDIAN("Obsidian"), BEDROCK("Bedrock"), PAID("Paid");

	private static final String CHEST = " Chest";

	private final String label;

	ChestKind(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public boolean isKuudra() {
		return this == PAID;
	}

	public static ChestKind named(String text) {
		String name = text.strip();
		while (name.endsWith(CHEST)) name = name.substring(0, name.length() - CHEST.length());
		for (ChestKind kind : values()) {
			if (name.equals(kind.label)) return kind;
		}
		return null;
	}
}
