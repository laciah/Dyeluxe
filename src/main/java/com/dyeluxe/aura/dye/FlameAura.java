package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.SpriteLook.FIRE;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.LAVA;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class FlameAura extends LayeredAura {
	private static final int UNTINTED = 0xFFFFFF;
	private static final int FLAME = 0xE25822;
	private static final int ORANGE = 0xFF8C32;
	private static final int DARK_RED = 0xB43214;
	private static final int LIGHT_ORANGE = 0xFFA03C;
	private static final int YELLOW = 0xFFDC78;

	public FlameAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(FIRE)
						.colours(UNTINTED)
						.amount(8).spin(0.1).climb(0.068)
						.radius(1.2, 1.5).height(0.05, 0.8)
						.life(18, 24).size(0.07, 0.1),
				ring(GENERIC)
						.colours(FLAME, ORANGE, DARK_RED)
						.amount(5).spin(0.1).climb(0.06)
						.radius(1.3, 1.6).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.12),
				rise(LAVA)
						.colours(UNTINTED)
						.amount(1.4).speed(0.09).gravity(0.008)
						.radius(1, 1.6).height(0.1, 0.6)
						.life(12, 18).size(0.06, 0.08));
		leaving(
				trail(FIRE)
						.colours(UNTINTED)
						.amount(6).speedKept(1.4)
						.life(6, 11).size(0.06, 0.08),
				trail(SPARK)
						.colours(LIGHT_ORANGE, YELLOW)
						.amount(5).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
