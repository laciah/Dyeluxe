package com.dyeluxe.render;

public record Look(double turn, double headPitch, double tilt) {
	private static final double LOOK_DISTANCE = 40;
	private static final double TURN_DEGREES = 20;
	private static final double USUAL_TILT_DEGREES = 7;
	private static final double EXTRA_TILT_DEGREES = 8;

	public static Look towards(double left, double up) {
		double sideways = Math.atan(left / LOOK_DISTANCE);
		double upwards = Math.atan(up / LOOK_DISTANCE);
		double tilt = Math.toRadians(USUAL_TILT_DEGREES - upwards * EXTRA_TILT_DEGREES);
		return new Look(-sideways * TURN_DEGREES, -upwards * TURN_DEGREES, tilt);
	}
}
