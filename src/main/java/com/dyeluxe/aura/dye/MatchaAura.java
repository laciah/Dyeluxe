package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class MatchaAura extends LayeredAura {
	private static final int MATCHA = 0x74A12E;
	private static final int DARK_MATCHA = 0x5F8723;
	private static final int LIGHT_MATCHA = 0x8CB946;
	private static final int MILK_FOAM = 0xE1F0BE;
	private static final int MATCHA_MILK = 0xCDE4A5;
	private static final int PALE_FOAM = 0xEBFAD2;
	private static final int BRIGHT_MATCHA = 0xA0C85A;

	public MatchaAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(MATCHA, DARK_MATCHA, LIGHT_MATCHA)
						.amount(7).spin(0.09).climb(0.06)
						.radius(1.1, 1.3).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(GENERIC)
						.colours(MILK_FOAM, MATCHA_MILK)
						.amount(5).spin(-0.07).climb(-0.06)
						.radius(1.45, 1.65).height(0.9, 1.7)
						.life(18, 26).size(0.1, 0.12),
				ring(GLITTER)
						.colours(PALE_FOAM)
						.amount(1.5).spin(0.08)
						.radius(1.1, 1.65).height(0.05, 1.7)
						.life(8, 12).size(0.06, 0.07));
		leaving(
				trail(GLITTER)
						.colours(BRIGHT_MATCHA, MILK_FOAM)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
