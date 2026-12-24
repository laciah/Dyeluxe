package com.dyeluxe.pirate.layer;

final class RepeatableRandom {
	private static final long MULTIPLIER = 16807;
	private static final long BIGGEST = 2147483647;
	private long state;

	RepeatableRandom(long seed) {
		state = seed;
	}

	double next() {
		state = state * MULTIPLIER % BIGGEST;
		return state / (double) BIGGEST;
	}

	double between(double least, double most) {
		return least + next() * (most - least);
	}
}
