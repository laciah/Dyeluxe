package com.dyeluxe.gui.compendium;

import com.dyeluxe.render.Easing;

final class HeadSpin {
	private static final double FULL_TURN = 2 * Math.PI;
	private static final double TURNS_BACK_AT = 7;
	private static final double SPEEDS_UP_AT = 5;
	private static final double STARTS_BOBBING_AT = 4;
	private static final double STOPS_BOBBING_AT = 7;
	private static final double BOB_SPEED = 2;
	private static final double SMALL_TURN = 0.002;
	private static final double SMALL_SPEED = 0.02;
	private static final double SMALL_BOB = 0.01;

	private double turn;
	private double speed;
	private double bobAmount;
	private double bobTime;

	void hover(double seconds) {
		speed += (1 - speed) * Easing.follow(seconds, SPEEDS_UP_AT);
		turn += speed * seconds;
		bobAmount += (1 - bobAmount) * Easing.follow(seconds, STARTS_BOBBING_AT);
		bobTime += BOB_SPEED * seconds;
	}

	boolean turnBack(double seconds) {
		turn = shortestWayBack(turn);
		double push = speed + TURNS_BACK_AT * turn;
		double slowDown = Math.exp(-TURNS_BACK_AT * seconds);
		turn = (turn + push * seconds) * slowDown;
		speed = (speed - TURNS_BACK_AT * push * seconds) * slowDown;
		bobAmount -= bobAmount * Easing.follow(seconds, STOPS_BOBBING_AT);
		if (Math.abs(turn) < SMALL_TURN && Math.abs(speed) < SMALL_SPEED && bobAmount < SMALL_BOB) return false;
		bobTime += BOB_SPEED * seconds;
		return true;
	}

	private static double shortestWayBack(double turn) {
		double withinOneTurn = ((turn + Math.PI) % FULL_TURN + FULL_TURN) % FULL_TURN;
		return withinOneTurn - Math.PI;
	}

	double turn() {
		return turn;
	}

	double bob(int height) {
		return Math.sin(bobTime) * bobAmount * height;
	}
}
