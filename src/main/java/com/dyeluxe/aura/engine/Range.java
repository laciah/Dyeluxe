package com.dyeluxe.aura.engine;

public record Range(double from, double to) {
	public double random() {
		return AuraRandom.between(from, to);
	}
}
