package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.CRITICAL_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class PeltAura extends LayeredAura {
	private static final int PELT = 0x50414C;
	private static final int LIGHT_PELT = 0x705A64;
	private static final int PALE_PELT = 0x92787A;
	private static final int TAN = 0xD6BC9C;
	private static final int DARK_TAN = 0xBEA080;
	private static final int CREAM = 0xFFF0D6;

	public PeltAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(PELT, LIGHT_PELT, PALE_PELT)
						.amount(8).spin(0.07).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.125),
				ring(GENERIC)
						.colours(TAN, DARK_TAN)
						.amount(2.5).spin(0.07).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.105),
				ring(CRITICAL_HIT)
						.colours(CREAM)
						.amount(2).spin(-0.05)
						.radius(1.6, 1.75).height(0.05, 1.7)
						.life(10, 14).size(0.07, 0.08));
		leaving(
				trail(CRITICAL_HIT)
						.colours(CREAM, TAN)
						.amount(8).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
