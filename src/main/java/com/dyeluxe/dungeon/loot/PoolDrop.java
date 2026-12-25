package com.dyeluxe.dungeon.loot;

import java.util.List;
import java.util.Map;

public record PoolDrop(Drop drop, int bookLevel, int weight, TileColour tileColour) {
	private static final String BETWEEN_VALUES = " \\| ";
	private static final Map<String, TileColour> SPECIAL_TILES = Map.of("gold", TileColour.JACKPOT, "rainbow", TileColour.RAINBOW);
	private static final int NOT_A_BOOK = 0;

	static PoolDrop read(String line) {
		List<String> values = List.of(line.split(BETWEEN_VALUES));
		List<String> nameAndLevel = List.of(values.getFirst().split(" "));
		Drop drop = Drop.valueOf(nameAndLevel.getFirst());
		int bookLevel = nameAndLevel.size() == 1 ? NOT_A_BOOK : Integer.parseInt(nameAndLevel.getLast());
		TileColour tileColour = SPECIAL_TILES.getOrDefault(values.getLast(), rarity(drop, bookLevel));
		return new PoolDrop(drop, bookLevel, Integer.parseInt(values.get(1)), tileColour);
	}

	public boolean isJackpot() {
		return SPECIAL_TILES.containsValue(tileColour);
	}

	public TileColour rarity() {
		return rarity(drop, bookLevel);
	}

	private static TileColour rarity(Drop drop, int bookLevel) {
		return drop.isBook() ? TileColour.ofBook(bookLevel) : drop.rarity();
	}
}
