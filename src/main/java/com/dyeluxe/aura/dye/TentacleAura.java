package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class TentacleAura extends LayeredAura {
	private static final int TENTACLE = 0x324D6C;
	private static final int DARK_BLUE = 0x233755;
	private static final int SEA_BLUE = 0x465A8C;
	private static final int GLOW_BLUE = 0x96BEF0;
	private static final int LIGHT_BLUE = 0x96B4E6;
	private static final int DUSTY_BLUE = 0x5A78AA;

	public TentacleAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(TENTACLE, DARK_BLUE, SEA_BLUE)
						.amount(9).spin(0.08).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.12),
				ring(GLOW)
						.colours(GLOW_BLUE)
						.amount(1.5).spin(0.08)
						.radius(1.25, 1.5).height(0.05, 1.7)
						.life(10, 14).size(0.07, 0.08));
		leaving(
				trail(SPARK)
						.colours(LIGHT_BLUE, DUSTY_BLUE)
						.amount(9).speedKept(1.4)
						.life(6, 11).size(0.06, 0.09));
	}
}
