package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.ENCHANTED_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class MidnightAura extends LayeredAura {
	private static final int MIDNIGHT = 0x50216C;
	private static final int DARK_MIDNIGHT = 0x371450;
	private static final int LIGHT_MIDNIGHT = 0x6E3791;
	private static final int PALE_LILAC = 0xD7BEFF;
	private static final int STAR_WHITE = 0xFFFFFF;
	private static final int LILAC = 0xC8B4FF;

	public MidnightAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(MIDNIGHT, DARK_MIDNIGHT, LIGHT_MIDNIGHT)
						.amount(8).spin(0.07).climb(0.06)
						.radius(1.2, 1.45).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.12),
				ring(ENCHANTED_HIT)
						.colours(PALE_LILAC)
						.amount(1.8).spin(-0.05)
						.radius(1.55, 1.75).height(0.05, 1.7)
						.life(10, 14).size(0.08, 0.09),
				ring(GLITTER)
						.colours(STAR_WHITE)
						.amount(1.8).spin(-0.05)
						.radius(1.55, 1.75).height(0.05, 1.7)
						.life(8, 12).size(0.06, 0.07));
		leaving(
				trail(GLITTER)
						.colours(STAR_WHITE, LILAC)
						.amount(10).speedKept(1.7)
						.life(6, 11).size(0.06, 0.09));
	}
}
