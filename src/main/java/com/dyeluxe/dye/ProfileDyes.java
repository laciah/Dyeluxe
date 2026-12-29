package com.dyeluxe.dye;

import java.util.Map;
import java.util.TreeMap;

final class ProfileDyes {
	static final int NOT_READ = -1;

	private final Map<String, Integer> counts = new TreeMap<>();
	private boolean menuRead;

	int dropped(String dye) {
		return counts.getOrDefault(dye, NOT_READ);
	}

	boolean menuRead() {
		return menuRead;
	}

	Map<String, Integer> counts() {
		return counts;
	}

	boolean readInMenu(String dye, int count) {
		boolean first = !menuRead;
		menuRead = true;
		Integer before = counts.put(dye, count);
		return first || before == null || before != count;
	}

	boolean gain(String dye, int amount) {
		if (amount == 0 || !counts.containsKey(dye)) return false;
		counts.merge(dye, amount, (count, gained) -> Math.max(0, count + gained));
		return true;
	}

	void loadCount(String dye, int count) {
		counts.put(dye, count);
	}

	void loadMenuRead(boolean read) {
		menuRead = read;
	}
}
