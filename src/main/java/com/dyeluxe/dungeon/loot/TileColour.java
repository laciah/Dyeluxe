package com.dyeluxe.dungeon.loot;

public enum TileColour {
	COMMON(0xB0C3D9),
	UNCOMMON(0x55FF55),
	RARE(0x5555FF),
	EPIC(0xAA00AA),
	LEGENDARY(0xFFAA00),
	SPECIAL(0xFF5555),
	JACKPOT(0xFFCB00),
	RAINBOW(0xFF55FF);

	private static final int UNCOMMON_BOOK = 5;
	private static final int RARE_BOOK = 6;
	private static final int EPIC_BOOK = 7;

	private final int colour;

	TileColour(int colour) {
		this.colour = colour;
	}

	public int colour() {
		return colour;
	}

	static TileColour ofBook(int level) {
		return switch (level) {
			case UNCOMMON_BOOK -> UNCOMMON;
			case RARE_BOOK -> RARE;
			case EPIC_BOOK -> EPIC;
			default -> COMMON;
		};
	}
}
