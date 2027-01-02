package com.dyeluxe.dungeon.loot;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public interface ChestRun {
	LootPool pool(ChestKind kind);

	String menuName();

	static ChestRun withShortName(String name) {
		Floor floor = Floor.withShortName(name);
		return floor != null ? floor : KuudraTier.withShortName(name);
	}

	static ChestRun withMenuName(String name) {
		Floor floor = Floor.withCroesusName(name);
		return floor != null ? floor : KuudraTier.withMenuName(name);
	}

	static ChestRun clicked(String name, List<String> lines) {
		return lines.stream().map(line -> clicked(name.strip(), line)).filter(Objects::nonNull).findFirst().orElse(null);
	}

	private static ChestRun clicked(String name, String line) {
		return switch (name) {
			case "The Catacombs" -> Floor.withFullName(line, false);
			case "Master Mode The Catacombs" -> Floor.withFullName(line, true);
			case "Kuudra's Hollow" -> KuudraTier.withFullName(line);
			default -> null;
		};
	}

	static boolean isRunMenu(String name) {
		return Floor.isCroesusRun(name) || KuudraTier.isRunMenu(name);
	}

	static ChestRun behindCutName(String name, ChestRun lastClicked, Collection<Drop> loot, ChestKind kind) {
		List<? extends ChestRun> possible = possibleRuns(name).filter(run -> run.pool(kind) != null && run.pool(kind).dropsAll(loot)).toList();
		if (lastClicked != null && possible.contains(lastClicked)) return lastClicked;
		return possible.size() == 1 ? possible.getFirst() : null;
	}

	private static Stream<? extends ChestRun> possibleRuns(String name) {
		if (KuudraTier.isRunMenu(name)) return Stream.of(KuudraTier.values());
		return Stream.of(Floor.values()).filter(floor -> floor.isMasterMode() == Floor.isMasterModeRun(name));
	}
}
