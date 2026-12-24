package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class CelesteAura extends LayeredAura {
	private static final int CELESTE = 0xB2FFFF;
	private static final int PALE_SKY = 0xE1FFFF;
	private static final int SKY_BLUE = 0x96E1F0;
	private static final int LIGHT_CELESTE = 0xC8FFFF;
	private static final int WHITE = 0xFFFFFF;
	private static final int CLOUD_WHITE = 0xE6FFFF;

	public CelesteAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.03, 0.06).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(CELESTE, PALE_SKY, SKY_BLUE)
						.amount(7).spin(0.05).climb(0.005)
						.radius(1.3, 2.2).height(0.05, 1.7)
						.life(18, 26).size(0.18, 0.3).opacity(0.45),
				rise(GLOW)
						.colours(LIGHT_CELESTE, WHITE)
						.amount(2.2).speed(0.035)
						.radius(1, 1.9).height(0.05, 0.8)
						.life(18, 26).size(0.06, 0.08));
		leaving(
				trail(GENERIC)
						.colours(CLOUD_WHITE)
						.amount(3).speedKept(1).rise(0.03)
						.life(6, 11).size(0.22, 0.3).opacity(0.4),
				trail(GLOW)
						.colours(LIGHT_CELESTE)
						.amount(5).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
