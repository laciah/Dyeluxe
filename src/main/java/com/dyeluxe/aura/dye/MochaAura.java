package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.arms;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class MochaAura extends LayeredAura {
	private static final int MOCHA = 0x967969;
	private static final int DARK_MOCHA = 0x785C4E;
	private static final int MILK = 0xF0E1CD;
	private static final int MILKY_COFFEE = 0xE1CDB4;
	private static final int CREAM = 0xFFF5E1;

	private static final double QUARTER_TURN = Math.PI / 2;

	public MochaAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				arms(GENERIC)
						.colours(MOCHA, DARK_MOCHA)
						.amount(5).arms(2).wobble(0.06)
						.spin(0.22).spinAfterwards(0.03).climb(0.088)
						.radius(1.3, 1.4).height(0, 0.08)
						.life(20, 24).size(0.09, 0.11),
				arms(GENERIC)
						.colours(MILK, MILKY_COFFEE)
						.amount(5).arms(2).startAngle(QUARTER_TURN).wobble(0.06)
						.spin(0.22).spinAfterwards(0.03).climb(0.088)
						.radius(1.3, 1.4).height(0, 0.08)
						.life(20, 24).size(0.09, 0.11),
				arms(GLITTER)
						.colours(CREAM)
						.amount(1.4).arms(2).wobble(0.06)
						.spin(0.22).spinAfterwards(0.03).climb(0.088)
						.radius(1.3, 1.4).height(0, 0.08)
						.life(20, 24).size(0.06, 0.07));
		leaving(
				trail(SPARK)
						.colours(MILK, MOCHA)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
