package com.dyeluxe.dungeon.loot;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Stream;

public enum Floor {
	F1, F2, F3, F4, F5, F6, F7,
	M1, M2, M3, M4, M5, M6, M7;

	private static final List<String> ROMAN = List.of("I", "II", "III", "IV", "V", "VI", "VII");
	private static final String MASTER_MODE = "M";
	private static final String CROESUS_MASTER_MODE = "Master ";
	private static final String CROESUS_RUN = "Catacombs - Flo";

	private final Map<ChestKind, LootPool> pools = LootFile.read(name(), number());

	public static void init() {}

	public int number() {
		return Integer.parseInt(name().substring(1));
	}

	public boolean isMasterMode() {
		return name().startsWith(MASTER_MODE);
	}

	public LootPool pool(ChestKind kind) {
		return pools.get(kind);
	}

	public String fullName() {
		return "Floor " + ROMAN.get(number() - 1);
	}

	public String croesusName() {
		return (isMasterMode() ? CROESUS_MASTER_MODE : "") + "Catacombs - " + fullName();
	}

	public static Floor withShortName(String name) {
		return first(floor -> floor.name().equals(name));
	}

	public static Floor withFullName(String name, boolean masterMode) {
		return first(floor -> floor.isMasterMode() == masterMode && floor.fullName().equals(name.strip()));
	}

	public static Floor withCroesusName(String name) {
		return first(floor -> floor.croesusName().equals(name.strip()));
	}

	public static boolean isCroesusRun(String name) {
		return name.contains(CROESUS_RUN);
	}

	public static Floor behindCutName(String croesusRun, Floor lastClicked, Collection<Drop> loot, ChestKind kind) {
		List<Floor> possible = Stream.of(values())
				.filter(floor -> floor.isMasterMode() == croesusRun.contains(CROESUS_MASTER_MODE))
				.filter(floor -> floor.pool(kind) != null && floor.pool(kind).dropsAll(loot))
				.toList();
		if (possible.contains(lastClicked)) return lastClicked;
		return possible.size() == 1 ? possible.getFirst() : null;
	}

	private static Floor first(Predicate<Floor> wanted) {
		return Stream.of(values()).filter(wanted).findFirst().orElse(null);
	}
}
