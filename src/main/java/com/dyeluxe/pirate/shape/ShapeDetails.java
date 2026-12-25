package com.dyeluxe.pirate.shape;

public record ShapeDetails(double first, double second, double third) {
	static final ShapeDetails NONE = new ShapeDetails(0, 0, 0);

	public static ShapeDetails card(double charge, double bulge, double whiteness) {
		return new ShapeDetails(charge, bulge, whiteness);
	}

	public static ShapeDetails ring(double inner, double outer, double haze) {
		return new ShapeDetails(inner, outer, haze);
	}

	public static ShapeDetails sparkle(double beamLength) {
		return new ShapeDetails(beamLength, 0, 0);
	}
}
