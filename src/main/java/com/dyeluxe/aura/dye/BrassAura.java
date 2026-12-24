package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.SpriteLook.VAULT;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class BrassAura extends LayeredAura {
	private static final int BRASS = 0xCD873C;
	private static final int LIGHT_BRASS = 0xEBB464;
	private static final int DARK_BRASS = 0xAF6E2D;
	private static final int UNTINTED = 0xFFFFFF;
	private static final int PALE_GOLD = 0xFFC878;
	private static final int WARM_GOLD = 0xD69650;

	public BrassAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GLITTER)
						.colours(BRASS, LIGHT_BRASS, DARK_BRASS)
						.amount(9).spin(0.08).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.1),
				ring(VAULT)
						.colours(UNTINTED)
						.amount(1.6).spin(0.08).climb(0.06)
						.radius(1.25, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.1));
		leaving(
				trail(SPARK)
						.colours(PALE_GOLD, WARM_GOLD)
						.amount(10).speedKept(1.7)
						.life(6, 11).size(0.06, 0.09));
	}
}
