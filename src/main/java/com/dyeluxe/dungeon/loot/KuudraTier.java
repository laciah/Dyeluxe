package com.dyeluxe.dungeon.loot;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

public enum KuudraTier implements ChestRun {
	BASIC("Basic"), HOT("Hot"), BURNING("Burning"), FIERY("Fiery"), INFERNAL("Infernal");

	private static final String MENU_START = "Kuudra - ";
	private static final String SHORT_START = "T";
	private static final String TIER = " Tier";

	private final String label;
	private final LootPool paidChest;

	KuudraTier(String label) {
		this.label = label;
		paidChest = LootFile.read("kuudra", label).get(ChestKind.PAID);
	}

	public static void init() {}

	@Override
	public LootPool pool(ChestKind kind) {
		return kind == ChestKind.PAID ? paidChest : null;
	}

	@Override
	public String menuName() {
		return MENU_START + label;
	}

	public String label() {
		return label;
	}

	public String fullName() {
		return label + TIER;
	}

	public String shortName() {
		return SHORT_START + (ordinal() + 1);
	}

	static KuudraTier withShortName(String name) {
		return first(tier -> tier.shortName().equals(name));
	}

	static KuudraTier withFullName(String name) {
		return first(tier -> tier.fullName().equals(name.strip()));
	}

	static boolean isRunMenu(String name) {
		return name.contains(MENU_START);
	}

	static KuudraTier withMenuName(String name) {
		if (!isRunMenu(name)) return null;
		String shownTier = name.substring(name.indexOf(MENU_START) + MENU_START.length()).strip();
		List<KuudraTier> possible = Stream.of(values()).filter(tier -> tier.fullName().startsWith(shownTier)).toList();
		return possible.size() == 1 ? possible.getFirst() : null;
	}

	private static KuudraTier first(Predicate<KuudraTier> wanted) {
		return Stream.of(values()).filter(wanted).findFirst().orElse(null);
	}
}
