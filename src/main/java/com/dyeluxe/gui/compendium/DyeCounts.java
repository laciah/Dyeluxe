package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.DyeCollection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class DyeCounts {
	private final List<DyeEntry> dyes;
	private final Map<String, DyeCount> counts = new HashMap<>();
	private DyeCount most = DyeCount.of(0);
	private int owned;
	private int version = -1;
	private int reads;

	DyeCounts(List<DyeEntry> dyes) {
		this.dyes = dyes;
	}

	private void refresh() {
		int now = DyeCollection.version();
		if (now == version) return;
		version = now;
		reads++;
		counts.clear();
		owned = 0;
		int highest = 0;
		for (DyeEntry dye : dyes) {
			DyeCount count = DyeCount.of(DyeCollection.dropped(dye.name()));
			counts.put(dye.name(), count);
			if (count.some()) owned++;
			highest = Math.max(highest, count.amount());
		}
		most = DyeCount.of(highest);
	}

	DyeCount of(DyeEntry dye) {
		refresh();
		return counts.getOrDefault(dye.name(), DyeCount.UNKNOWN);
	}

	DyeCount most() {
		refresh();
		return most;
	}

	int owned() {
		refresh();
		return owned;
	}

	int version() {
		refresh();
		return version;
	}

	int reads() {
		refresh();
		return reads;
	}
}
