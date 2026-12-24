package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.Dyes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class DyeSearch {
	private final DyeFilter filter;
	private final List<DyeEntry> all = Dyes.shown().stream().map(DyeEntry::of).toList();
	private final DyeCounts counts = new DyeCounts(all);

	private List<DyeEntry> found = all;
	private String foundFor;

	private List<DyeEntry> shown;
	private List<DyeEntry> shownFrom;
	private int shownVersion;
	private String shownSource;
	private boolean shownObtained;

	DyeSearch(DyeFilter filter) {
		this.filter = filter;
	}

	DyeCounts counts() {
		return counts;
	}

	int size() {
		return all.size();
	}

	DyeEntry named(String name) {
		if (name == null) return null;
		for (DyeEntry dye : all) {
			if (dye.name().equals(name)) return dye;
		}
		return null;
	}

	List<DyeEntry> shown(String typed) {
		List<DyeEntry> list = matching(typed);
		if (!filter.active()) return list;
		int version = counts.version();
		if (shown == null || shownFrom != list || shownVersion != version || !filter.same(shownSource, shownObtained)) {
			shown = filtered(list);
			shownFrom = list;
			shownVersion = version;
			shownSource = filter.source();
			shownObtained = filter.obtainedOnly();
		}
		return shown;
	}

	private List<DyeEntry> matching(String typed) {
		if (typed.equals(foundFor)) return found;
		foundFor = typed;
		String search = typed.trim().toLowerCase(Locale.ROOT);
		if (search.isEmpty()) return found = all;
		found = new ArrayList<>();
		for (DyeEntry dye : all) {
			if (dye.searchName().contains(search)) found.add(dye);
		}
		return found;
	}

	private List<DyeEntry> filtered(List<DyeEntry> list) {
		String source = filter.source();
		List<DyeEntry> kept = new ArrayList<>();
		for (DyeEntry dye : list) {
			if (filter.obtainedOnly() && !counts.of(dye).some()) continue;
			if (source == null || source.equals(Dyes.group(dye.name()))) kept.add(dye);
		}
		return kept;
	}
}
