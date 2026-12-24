package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class PearlescentAura extends LayeredAura {
	private static final int DEEP_TEAL = 0x186E6C;
	private static final int TEAL = 0x34A096;
	private static final int LIGHT_TEAL = 0x82DECC;
	private static final int PEARL_MINT = 0xBEFFE4;
	private static final int PEARL_ROSE = 0xFFD6EC;
	private static final int PEARL_LILAC = 0xD6CEFF;
	private static final int PEARL_CREAM = 0xFFFAE8;

	public PearlescentAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.02, 0.05).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(DEEP_TEAL, TEAL, LIGHT_TEAL)
						.amount(7).spin(0.05).climb(0.005)
						.radius(1.3, 2.2).height(0.05, 1.7)
						.life(18, 26).size(0.18, 0.3).opacity(0.6),
				ring(GLOW)
						.colours(PEARL_MINT, PEARL_ROSE, PEARL_LILAC, PEARL_CREAM)
						.amount(3).spin(0.05).climb(0.012)
						.radius(1.25, 1.8).height(0.05, 1.7)
						.life(18, 26).size(0.075, 0.1));
		leaving(
				trail(GENERIC)
						.colours(TEAL, LIGHT_TEAL)
						.amount(3).speedKept(1).rise(0.03)
						.life(6, 11).size(0.22, 0.3).opacity(0.45),
				trail(GLOW)
						.colours(PEARL_MINT, PEARL_ROSE, PEARL_LILAC, PEARL_CREAM)
						.amount(6).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
