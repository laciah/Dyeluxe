package com.dyeluxe.drop;

import java.util.List;
import java.util.regex.Pattern;

record DropMessage(String line, FoundDye foundDye, DyeHelmetResult helmetResultAbove, DyeHelmetResult helmetResultBelow) {
	private static final Pattern RNG_METER = Pattern.compile("RNG METER! Reselected the [A-Za-z ]+ Dye for .*");

	static DropMessage read(String plain) {
		List<String> lines = plain.lines().filter(line -> !line.isBlank()).map(String::strip).toList();
		String first = lines.isEmpty() ? "" : lines.get(0);
		String second = lines.size() > 1 ? lines.get(1) : "";

		DyeHelmetResult firstResult = DyeHelmetResult.read(first);
		if (firstResult != null) return new DropMessage(second, FoundDye.read(second), firstResult, null);
		return new DropMessage(first, FoundDye.read(first), null, DyeHelmetResult.read(second));
	}

	boolean comesBeforeDrop() {
		boolean onlyHelmetResult = helmetResultAbove != null && line.isEmpty();
		return onlyHelmetResult || RNG_METER.matcher(line).matches();
	}
}
