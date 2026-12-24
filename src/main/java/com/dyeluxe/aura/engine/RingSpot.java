package com.dyeluxe.aura.engine;

import static com.dyeluxe.aura.engine.AuraRandom.between;

public record RingSpot(double angle, double radius, double height) {
	public static RingSpot random(double innerRadius, double outerRadius, double lowest, double highest) {
		return new RingSpot(AuraRandom.angle(), between(innerRadius, outerRadius), between(lowest, highest));
	}
}
