package com.dyeluxe.dungeon.roll;

import java.util.ArrayList;
import java.util.List;

final class ClackRhythm {
	private static final int FAST_CLACKS = 22;
	private static final double FAST_CLACKS_PER_SECOND = 16;
	private static final List<Double> GAPS_AFTER_THAT = List.of(
			.038, .024, .108, .137, .081, .085, .086, .131, .151, .159,
			.153, .149, .158, .168, .163, .235, .291, .323, .432, .619);

	static final List<Double> TIMES = times();

	private ClackRhythm() {}

	private static List<Double> times() {
		List<Double> times = new ArrayList<>();
		for (int clack = 0; clack < FAST_CLACKS; clack++) {
			times.add(RollTimeline.ROLL_STARTS + clack / FAST_CLACKS_PER_SECOND);
		}
		for (double gap : GAPS_AFTER_THAT) times.add(times.getLast() + gap);
		return List.copyOf(times);
	}
}
