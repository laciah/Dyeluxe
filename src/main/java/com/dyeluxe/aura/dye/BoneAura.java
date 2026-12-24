package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.CRITICAL_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class BoneAura extends LayeredAura {
	private static final int LIGHT_BONE = 0xE8E0D0;
	private static final int IVORY = 0xF8F4E8;
	private static final int DARK_BONE = 0xD2C8B4;
	private static final int WARM_WHITE = 0xFFFCF0;
	private static final int CREAM = 0xFFFAEE;
	private static final int BONE = 0xE3DAC9;

	public BoneAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(LIGHT_BONE, IVORY, DARK_BONE)
						.amount(9).spin(0.07).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.12),
				ring(CRITICAL_HIT)
						.colours(WARM_WHITE)
						.amount(2.5).spin(-0.05)
						.radius(1.55, 1.7).height(0.05, 1.7)
						.life(10, 14).size(0.07, 0.08));
		leaving(
				trail(SPARK)
						.colours(CREAM, BONE)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
