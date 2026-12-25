package com.dyeluxe.pirate.shape;

public record ShapeArea(double left, double top, double right, double bottom) {
	public static ShapeArea around(double reach) {
		return new ShapeArea(-reach, -reach, reach, reach);
	}

	ShapeArea wider(double across, double down) {
		return new ShapeArea(left - across, top - down, right + across, bottom + down);
	}
}
