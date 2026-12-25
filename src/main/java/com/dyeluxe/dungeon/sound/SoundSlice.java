package com.dyeluxe.dungeon.sound;

import java.util.Iterator;
import java.util.List;

record SoundSlice(String file, double startsAt, double lasts, double skips, double speed, double volume,
		double lowest, double highest) {
	private static final String BETWEEN_VALUES = "\\s*\\|\\s*";

	static SoundSlice read(String line) {
		Iterator<String> values = List.of(line.strip().split(BETWEEN_VALUES)).iterator();
		return new SoundSlice(values.next(), number(values), number(values), number(values), number(values),
				number(values), number(values), number(values));
	}

	private static double number(Iterator<String> values) {
		return Double.parseDouble(values.next());
	}
}
