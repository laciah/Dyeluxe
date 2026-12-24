package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.EFFECT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.OMINOUS;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class LividAura extends LayeredAura {
	private static final int LIVID = 0xCEB7AA;
	private static final int LIGHT_LIVID = 0xE6D7CD;
	private static final int DARK_LIVID = 0xB4A096;
	private static final int PALE_LIVID = 0xEBDCD2;

	public LividAura() {
		super(outward(0.04, 0.07).spinning(2.2).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(LIVID, LIGHT_LIVID, DARK_LIVID)
						.amount(9).spin(0.17).climb(0.088).shrink(1.04)
						.radius(0.4, 0.55).height(0, 0.1)
						.life(20, 24).size(0.09, 0.12),
				ring(OMINOUS)
						.colours(PALE_LIVID)
						.amount(1.8).spin(0.17).climb(0.088).shrink(1.04)
						.radius(0.4, 0.55).height(0, 0.1)
						.life(10, 14).size(0.14, 0.17));
		leaving(
				trail(EFFECT)
						.colours(PALE_LIVID)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
