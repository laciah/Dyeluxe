package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.rain;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.LEAF;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class HollyAura extends LayeredAura {
	private static final int LEAF_GREEN = 0x467850;
	private static final int DARK_LEAF = 0x325F3C;
	private static final int BERRY_RED = 0xE61E28;
	private static final int SNOW = 0xF0F8FF;
	private static final int BRIGHT_GREEN = 0x50A05A;
	private static final int BRIGHT_BERRY = 0xE62832;

	public HollyAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(LEAF)
						.colours(LEAF_GREEN, DARK_LEAF)
						.amount(5).spin(0.05).climb(0.06)
						.radius(1.3, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(GLOW)
						.colours(BERRY_RED)
						.amount(1.6).spin(0.05).climb(0.06)
						.radius(1.32, 1.48).height(0.05, 0.8)
						.life(18, 26).size(0.07, 0.08),
				rain(GENERIC)
						.colours(SNOW)
						.amount(1.2).speed(0.035)
						.radius(0.7, 1.8).height(1.7, 1.9)
						.life(24, 32).size(0.05, 0.06));
		leaving(
				trail(SPARK)
						.colours(BRIGHT_GREEN, BRIGHT_BERRY)
						.amount(8).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09),
				trail(LEAF)
						.colours(LEAF_GREEN)
						.amount(4).speedKept(1.4).gravity(0.005)
						.life(6, 11).size(0.09, 0.1));
	}
}
