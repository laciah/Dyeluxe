package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.arms;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.SpriteLook.DRIP_FALL;
import static com.dyeluxe.aura.layered.SpriteLook.DRIP_LAND;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class CarmineAura extends LayeredAura {
	private static final int CARMINE = 0x960018;
	private static final int BRIGHT_CARMINE = 0xB90F28;
	private static final int DARK_CARMINE = 0x780012;
	private static final int LIGHT_RED = 0xFF5A64;
	private static final int PINK = 0xFF9696;
	private static final int BLOOD_RED = 0xAF0A23;

	private static final double SIXTH_OF_A_TURN = Math.PI / 3;

	public CarmineAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				arms(GENERIC)
						.colours(CARMINE, BRIGHT_CARMINE, DARK_CARMINE)
						.amount(8).arms(3).wobble(0.06)
						.spin(0.2).spinAfterwards(0.03).climb(0.088)
						.radius(1.3, 1.4).height(0, 0.08)
						.life(20, 24).size(0.09, 0.11),
				arms(GLITTER)
						.colours(LIGHT_RED, PINK)
						.amount(2).arms(3).wobble(0.06)
						.spin(0.2).spinAfterwards(0.03).climb(0.088)
						.radius(1.3, 1.4).height(0, 0.08)
						.life(20, 24).size(0.06, 0.07),
				arms(GLITTER)
						.colours(LIGHT_RED, PINK)
						.amount(2.2).arms(3).startAngle(SIXTH_OF_A_TURN).wobble(0.06)
						.spin(-0.24).spinAfterwards(0.03).climb(0.088)
						.radius(0.9, 0.98).height(0, 0.08)
						.life(20, 24).size(0.05, 0.06),
				ring(GENERIC)
						.colours(CARMINE, BRIGHT_CARMINE, DARK_CARMINE)
						.amount(2).spin(0.05)
						.radius(1.3, 1.42).height(0.03, 0.08)
						.life(10, 14).size(0.07, 0.09).opacity(0.8),
				rise(DRIP_FALL)
						.colours(BLOOD_RED)
						.amount(0.7).speed(0.03).gravity(0.03)
						.radius(1.25, 1.45).height(1.4, 1.65)
						.life(18, 22).size(0.07, 0.09));
		leaving(
				trail(GLITTER)
						.colours(LIGHT_RED, BRIGHT_CARMINE)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09),
				trail(DRIP_LAND)
						.colours(BLOOD_RED)
						.amount(4).speedKept(1.4).gravity(0.04)
						.life(9, 13).size(0.08, 0.1));
	}
}
