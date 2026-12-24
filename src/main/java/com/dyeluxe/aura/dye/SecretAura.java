package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.CRITICAL_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class SecretAura extends LayeredAura {
	private static final int SECRET = 0x7D7D7D;
	private static final int LIGHT_GREY = 0xA5A5AA;
	private static final int DARK_GREY = 0x5F5F64;
	private static final int SILVER = 0xE6E8F0;
	private static final int WHITE = 0xFFFFFF;

	public SecretAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(SECRET, LIGHT_GREY, DARK_GREY)
						.amount(8).spin(0.07).climb(0.06)
						.radius(1.2, 1.45).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(GLITTER)
						.colours(SILVER)
						.amount(2.5).spin(-0.05)
						.radius(1.5, 1.7).height(0.05, 1.7)
						.life(8, 12).size(0.06, 0.07),
				ring(CRITICAL_HIT)
						.colours(WHITE)
						.amount(1.2).spin(-0.05)
						.radius(1.5, 1.7).height(0.05, 1.7)
						.life(10, 14).size(0.07, 0.08));
		leaving(
				trail(SPARK)
						.colours(SILVER, WHITE)
						.amount(10).speedKept(1.7)
						.life(6, 11).size(0.06, 0.09));
	}
}
