package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.SpriteLook.COPPER_FIRE;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class JadeAura extends LayeredAura {
	private static final int JADE = 0x00A86B;
	private static final int LIGHT_JADE = 0x50D79B;
	private static final int PALE_JADE = 0xAAFFD2;
	private static final int GREY_JADE = 0x4B9682;
	private static final int SEA_GREEN = 0x5FB9A0;
	private static final int LIGHT_SEA_GREEN = 0x78D2B9;
	private static final int PALE_SEA_GREEN = 0x8CE1C8;
	private static final int UNTINTED = 0xFFFFFF;
	private static final int BRIGHT_JADE = 0x50DC96;

	public JadeAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GLOW)
						.colours(JADE, LIGHT_JADE, PALE_JADE)
						.amount(6).spin(0.04).climb(0.06)
						.radius(1.45, 1.65).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.1),
				ring(GLOW)
						.colours(GREY_JADE, SEA_GREEN, LIGHT_SEA_GREEN)
						.amount(5).spin(0.07).climb(0.065)
						.radius(1, 1.25).height(0.05, 0.8)
						.life(14, 20).size(0.06, 0.08),
				rise(GLOW)
						.colours(SEA_GREEN, PALE_SEA_GREEN)
						.amount(1.6).speed(0.015).outward(0.01)
						.radius(1, 1.3).height(0.1, 1.5)
						.life(10, 14).size(0.05, 0.06),
				ring(COPPER_FIRE)
						.colours(UNTINTED)
						.amount(0.6).spin(0.1).climb(0.065)
						.radius(1, 1.2).height(0.05, 0.8)
						.life(14, 18).size(0.06, 0.07));
		leaving(
				trail(SPARK)
						.colours(BRIGHT_JADE, LIGHT_SEA_GREEN)
						.amount(9).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
