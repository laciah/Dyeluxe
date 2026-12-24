package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.rain;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.DUST;
import static com.dyeluxe.aura.layered.GameLook.FIREWORK;
import static com.dyeluxe.aura.layered.GameLook.SPLASH;
import static com.dyeluxe.aura.layered.GameLook.STILL_BUBBLE;
import static com.dyeluxe.aura.layered.GameLook.WATER_DROP;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class AquamarineAura extends LayeredAura {
	private static final int AQUA = 0x7FFFD4;
	private static final int TEAL = 0x40C8B4;
	private static final int DEEP_TEAL = 0x2896A5;
	private static final int FOAM = 0xE6FFFA;
	private static final int WATER = 0x5A96FF;
	private static final int WHITE = 0xFFFFFF;

	public AquamarineAura() {
		super(outward(0.03, 0.06).spinning(1).upward(0.02, 0.07).slowdown(0.95).lasting(10, 15).gravity(0.025));
		around(
				ring(DUST)
						.colours(AQUA, TEAL, DEEP_TEAL, FOAM)
						.amount(7).spin(0.12).climb(0.06)
						.radius(1.1, 1.4).height(0.5, 0.8)
						.life(20, 28).size(0.08, 0.12),
				ring(STILL_BUBBLE)
						.colours(WHITE)
						.amount(2).spin(0.12).climb(0.07)
						.radius(1.0, 1.3).height(0.5, 0.8)
						.life(16, 24).size(0.06, 0.06),
				rain(WATER_DROP)
						.colours(WATER)
						.amount(1).speed(0.02).gravity(0.03)
						.radius(0.9, 1.3).height(2.4, 2.8)
						.life(12, 18).size(0.06, 0.06));
		leaving(
				trail(SPLASH)
						.colours(WATER, FOAM)
						.amount(6).speedKept(1.2).slowdown(0.94).gravity(0.04)
						.life(9, 13).size(0.09, 0.09),
				trail(FIREWORK)
						.colours(FOAM, AQUA)
						.amount(3).speedKept(1).slowdown(0.92).rise(0.02)
						.life(6, 10).size(0.07, 0.07));
	}
}
