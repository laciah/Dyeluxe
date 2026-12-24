package com.dyeluxe.aura.engine;

public record Fling(Range outward, double spin, Range upward, double slowdown, Range life, double gravity) {
	private static final Range NOT_SET = new Range(0, 0);

	public static Fling outward(double slowest, double fastest) {
		return new Fling(new Range(slowest, fastest), 1, NOT_SET, 1, NOT_SET, 0);
	}

	public Fling spinning(double timesFaster) {
		return new Fling(outward, timesFaster, upward, slowdown, life, gravity);
	}

	public Fling upward(double slowest, double fastest) {
		return new Fling(outward, spin, new Range(slowest, fastest), slowdown, life, gravity);
	}

	public Fling slowdown(double speedKeptPerTick) {
		return new Fling(outward, spin, upward, speedKeptPerTick, life, gravity);
	}

	public Fling lasting(int shortest, int longest) {
		return new Fling(outward, spin, upward, slowdown, new Range(shortest, longest), gravity);
	}

	public Fling gravity(double perTick) {
		return new Fling(outward, spin, upward, slowdown, life, perTick);
	}
}
