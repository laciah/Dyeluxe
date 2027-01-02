package com.dyeluxe.dungeon.loot;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Stream;

public enum Floor implements ChestRun {
	F1, F2, F3, F4, F5, F6, F7,
	M1, M2, M3, M4, M5, M6, M7;

	private static final List<String> ROMAN = List.of("I", "II", "III", "IV", "V", "VI", "VII");
	private static final String MASTER_MODE = "M";
	private static final String CROESUS_MASTER_MODE = "Master ";
	private static final String CROESUS_RUN = "Catacombs - Flo";

	private final Map<ChestKind, LootPool> pools = LootFile.read("floor_" + number(), name());

	public static void init() {}

	public int number() {
		return Integer.parseInt(name().substring(1));
	}

	public boolean isMasterMode() {
		return name().startsWith(MASTER_MODE);
	}

	@Override
	public LootPool pool(ChestKind kind) {
		return pools.get(kind);
	}

	public String fullName() {
		return "Floor " + ROMAN.get(number() - 1);
	}

	@Override
	public String menuName() {
		return (isMasterMode() ? CROESUS_MASTER_MODE : "") + "Catacombs - " + fullName();
	}

	public static Floor withShortName(String name) {
		return first(floor -> floor.name().equals(name));
	}

	public static Floor withFullName(String name, boolean masterMode) {
		return first(floor -> floor.isMasterMode() == masterMode && floor.fullName().equals(name.strip()));
	}

	public static Floor withCroesusName(String name) {
		return first(floor -> floor.menuName().equals(name.strip()));
	}

	public static boolean isCroesusRun(String name) {
		return name.contains(CROESUS_RUN);
	}

	static boolean isMasterModeRun(String name) {
		return name.contains(CROESUS_MASTER_MODE);
	}

	private static Floor first(Predicate<Floor> wanted) {
		return Stream.of(values()).filter(wanted).findFirst().orElse(null);
	}
}
