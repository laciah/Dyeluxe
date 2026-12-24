package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class NyanzaAura extends LayeredAura {
	private static final int NYANZA = 0xE9FFDB;
	private static final int LIGHT_GREEN = 0xD2F5BE;
	private static final int PALE_GREEN = 0xF5FFF0;
	private static final int WARM_WHITE = 0xFFFFFA;
	private static final int SOFT_GREEN = 0xE6FFD7;
	private static final int WHITE = 0xFFFFFF;

	public NyanzaAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.02, 0.05).slowdown(0.92).lasting(8, 12));
		around(
				ring(GLOW)
						.colours(NYANZA, LIGHT_GREEN, PALE_GREEN)
						.amount(7).spin(0.05).climb(0.06)
						.radius(1.3, 1.55).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.1),
				ring(GLITTER)
						.colours(WARM_WHITE, SOFT_GREEN)
						.amount(3).spin(0.05).climb(0.01)
						.radius(1.2, 1.7).height(0.05, 1.7)
						.life(8, 12).size(0.05, 0.06));
		leaving(
				trail(GLITTER)
						.colours(NYANZA, WHITE)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
