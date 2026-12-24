package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class FossilAura extends LayeredAura {
	private static final int FOSSIL = 0x866F12;
	private static final int LIGHT_FOSSIL = 0xAF9641;
	private static final int SAND = 0xCDB46E;
	private static final int PALE_SAND = 0xE1C88C;
	private static final int AMBER = 0xFFAA28;
	private static final int DARK_AMBER = 0xF08C14;
	private static final int LIGHT_AMBER = 0xFFB43C;

	public FossilAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(FOSSIL, LIGHT_FOSSIL)
						.amount(6).spin(0.07).climb(0.06)
						.radius(1.2, 1.4).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(GENERIC)
						.colours(SAND, PALE_SAND)
						.amount(6).spin(-0.06).climb(0.06)
						.radius(1.45, 1.65).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(GLOW)
						.colours(AMBER, DARK_AMBER)
						.amount(1.5).spin(0.04)
						.radius(1.3, 1.55).height(0.05, 1.7)
						.life(12, 16).size(0.07, 0.08));
		leaving(
				trail(SPARK)
						.colours(LIGHT_AMBER, SAND)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
