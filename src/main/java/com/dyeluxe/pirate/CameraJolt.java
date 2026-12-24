package com.dyeluxe.pirate;

import com.dyeluxe.pirate.timeline.PopupClock;

public final class CameraJolt {
	private static final double START = .15;
	private static final double LENGTH = .45;
	private static final double HALF_SCREEN = 540;
	private static final float USUAL_VIEW = 70;
	private static final double SIDEWAYS_DISTANCE = 62;
	private static final double SIDEWAYS_SHAKES_PER_SECOND = 3.97;
	private static final double UPWARD_DISTANCE = 39;
	private static final double UPWARD_SHAKES_PER_SECOND = 3.5;

	public record Turn(float yaw, float pitch) {}

	private CameraJolt() {}

	static Turn turn(double seconds, float fieldOfView) {
		double time = PopupClock.cardTime(seconds) - START;
		if (time <= 0 || time >= LENGTH) return null;
		double strength = Math.pow(1 - time / LENGTH, 2);
		double sideways = strength * SIDEWAYS_DISTANCE * wave(time, SIDEWAYS_SHAKES_PER_SECOND);
		double upwards = strength * UPWARD_DISTANCE * wave(time, UPWARD_SHAKES_PER_SECOND);
		double view = fieldOfView > 1 ? fieldOfView : USUAL_VIEW;
		double halfView = Math.tan(Math.toRadians(view / 2));
		return new Turn((float) -angleTo(sideways, halfView), (float) angleTo(upwards, halfView));
	}

	private static double wave(double time, double shakesPerSecond) {
		return Math.sin(2 * Math.PI * shakesPerSecond * time);
	}

	private static double angleTo(double distance, double halfView) {
		return Math.toDegrees(Math.atan(distance / HALF_SCREEN * halfView));
	}
}
