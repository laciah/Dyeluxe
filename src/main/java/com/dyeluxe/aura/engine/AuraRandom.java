package com.dyeluxe.aura.engine;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class AuraRandom {
	private static final RandomSource RANDOM = RandomSource.create();

	private static final double FULL_TURN = Math.PI * 2;

	private AuraRandom() {}

	public static double between(double from, double to) {
		return from + RANDOM.nextDouble() * (to - from);
	}

	public static int below(int bound) {
		return RANDOM.nextInt(bound);
	}

	public static double angle() {
		return RANDOM.nextDouble() * FULL_TURN;
	}

	public static int pick(int[] colours) {
		return colours[RANDOM.nextInt(colours.length)];
	}

	public static Vec3 direction() {
		double height = RANDOM.nextDouble() * 2 - 1;
		double angle = RANDOM.nextDouble() * FULL_TURN;
		double flatLength = Math.sqrt(1 - height * height);
		return new Vec3(flatLength * Math.cos(angle), height, flatLength * Math.sin(angle));
	}

	static int count(double average) {
		return (int) average + (RANDOM.nextDouble() < average % 1 ? 1 : 0);
	}
}
