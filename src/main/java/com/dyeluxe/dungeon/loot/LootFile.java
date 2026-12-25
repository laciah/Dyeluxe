package com.dyeluxe.dungeon.loot;

import com.dyeluxe.file.ModFile;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class LootFile {
	private static final String TITLE = "=== ";

	private LootFile() {}

	static Map<ChestKind, LootPool> read(String floor, int number) {
		Map<ChestKind, List<PoolDrop>> drops = new EnumMap<>(ChestKind.class);
		List<PoolDrop> current = new ArrayList<>();
		for (String line : ModFile.lines("loot/floor_" + number + ".txt")) {
			if (line.startsWith(TITLE)) {
				current = new ArrayList<>();
				ChestKind kind = kindIn(line, floor);
				if (kind != null) drops.put(kind, current);
			} else if (!line.isBlank()) {
				current.add(PoolDrop.read(line));
			}
		}
		Map<ChestKind, LootPool> pools = new EnumMap<>(ChestKind.class);
		drops.forEach((kind, found) -> pools.put(kind, new LootPool(found)));
		return pools;
	}

	private static ChestKind kindIn(String title, String floor) {
		String start = TITLE + floor + " ";
		return title.startsWith(start) ? ChestKind.named(title.substring(start.length())) : null;
	}
}
