package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.CHERRY;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class NadeshikoAura extends LayeredAura {
	private static final int UNTINTED = 0xFFFFFF;
	private static final int BLOSSOM_WHITE = 0xFFF5FA;

	public NadeshikoAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.02, 0.05).slowdown(0.92).lasting(8, 12));
		around(
				ring(CHERRY)
						.colours(UNTINTED)
						.amount(7).spin(0.04).climb(0.06)
						.radius(1.45, 1.7).height(0.05, 0.8)
						.life(18, 26).size(0.1, 0.12),
				ring(GLITTER)
						.colours(BLOSSOM_WHITE)
						.amount(2.5).spin(0.04).climb(0.005)
						.radius(1.4, 1.7).height(0.05, 1.7)
						.life(8, 12).size(0.06, 0.07));
		leaving(
				trail(CHERRY)
						.colours(UNTINTED)
						.amount(9).speedKept(1.6).gravity(0.005)
						.life(6, 11).size(0.09, 0.11));
	}
}
