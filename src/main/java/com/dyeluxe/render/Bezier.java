package com.dyeluxe.render;

public final class Bezier {
	private static final int PULL_OF_A_HANDLE = 3;
	private static final int HALVINGS = 20;
	private static final double EASE_FIRST_ACROSS = .25;
	private static final double EASE_FIRST_UP = .1;
	private static final double EASE_SECOND_ACROSS = .25;
	private static final double EASE_SECOND_UP = 1;

	private Bezier() {}

	public static double at(double progress, double first, double second) {
		double rest = 1 - progress;
		double nearFirst = PULL_OF_A_HANDLE * rest * rest * progress;
		double nearSecond = PULL_OF_A_HANDLE * rest * progress * progress;
		return nearFirst * first + nearSecond * second + progress * progress * progress;
	}

	public static double ease(double progress) {
		double low = 0;
		double high = 1;
		for (int halving = 0; halving < HALVINGS; halving++) {
			double middle = (low + high) / 2;
			if (at(middle, EASE_FIRST_ACROSS, EASE_SECOND_ACROSS) < progress) low = middle;
			else high = middle;
		}
		return at(low, EASE_FIRST_UP, EASE_SECOND_UP);
	}
}
