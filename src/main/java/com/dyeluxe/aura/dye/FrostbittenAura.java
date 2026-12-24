package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.CRITICAL_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class FrostbittenAura extends LayeredAura {
	private static final int FROSTBITTEN = 0x09D8EB;
	private static final int LIGHT_ICE = 0x96F5FF;
	private static final int DEEP_ICE = 0x00A0C8;
	private static final int ICE = 0x78E6F5;
	private static final int PALE_ICE = 0xC8FAFF;
	private static final int WHITE = 0xFFFFFF;

	public FrostbittenAura() {
		super(outward(0.04, 0.07).spinning(2.4).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(CRITICAL_HIT)
						.colours(FROSTBITTEN, LIGHT_ICE, DEEP_ICE)
						.amount(8).spin(0.14).climb(0.005)
						.radius(1, 1.3).height(0.05, 1.7)
						.life(18, 26).size(0.07, 0.09),
				ring(GENERIC)
						.colours(ICE, PALE_ICE)
						.amount(4).spin(0.05).climb(0.005)
						.radius(1.3, 2.2).height(0.05, 0.9)
						.life(18, 26).size(0.18, 0.3).opacity(0.45));
		leaving(
				trail(SPARK)
						.colours(LIGHT_ICE, WHITE)
						.amount(9).speedKept(1.8)
						.life(6, 11).size(0.06, 0.09));
	}
}
