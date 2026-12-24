package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class WildStrawberryAura extends LayeredAura {
	private static final int WILD_STRAWBERRY = 0xFF43A4;
	private static final int BERRY_RED = 0xEB1E5A;
	private static final int LIGHT_PINK = 0xFF78B9;
	private static final int SEED_YELLOW = 0xFFE650;
	private static final int PINK = 0xFF6EB9;
	private static final int PALE_PINK = 0xFFC8E6;

	public WildStrawberryAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(WILD_STRAWBERRY, BERRY_RED, LIGHT_PINK)
						.amount(9).spin(0.08).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.12),
				ring(GENERIC)
						.colours(SEED_YELLOW)
						.amount(2).spin(0.08).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.04, 0.05));
		leaving(
				trail(SPARK)
						.colours(PINK, PALE_PINK)
						.amount(10).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
