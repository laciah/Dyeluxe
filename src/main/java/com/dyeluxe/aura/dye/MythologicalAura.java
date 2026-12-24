package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GALACTIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLINT;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class MythologicalAura extends LayeredAura {
	private static final int GOLD = 0xD7C846;
	private static final int LIGHT_GOLD = 0xF5E682;
	private static final int OLIVE_GOLD = 0xAAA528;
	private static final int UNTINTED = 0xFFFFFF;
	private static final int PALE_GOLD = 0xF0DC6E;
	private static final int GREEN = 0x78E65A;

	public MythologicalAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GALACTIC)
						.colours(GOLD, LIGHT_GOLD, OLIVE_GOLD)
						.amount(7).spin(0.06).climb(0.06)
						.radius(1.4, 1.6).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.09),
				ring(GLINT)
						.colours(UNTINTED)
						.amount(3.5).spin(-0.08).climb(0.065)
						.radius(0.95, 1.15).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.1));
		leaving(
				trail(SPARK)
						.colours(PALE_GOLD, GREEN)
						.amount(10).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
