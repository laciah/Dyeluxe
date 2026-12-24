package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.AuraLayer;
import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.arms;
import static com.dyeluxe.aura.layered.AuraLayer.rain;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.GameLook.DUST;
import static com.dyeluxe.aura.layered.GameLook.FIREWORK;
import static com.dyeluxe.aura.layered.GameLook.STILL_DROP;
import static com.dyeluxe.aura.layered.GameLook.STILL_SPLASH;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class ChocolateAura extends LayeredAura {
	private static final int MILK = 0x965F37;
	private static final int DARK = 0x5C3720;
	private static final int COCOA = 0x3C2314;
	private static final int GOLD = 0xFFC83C;
	private static final int LIGHT_GOLD = 0xFFEB8C;
	private static final double THIRD_OF_A_TURN = Math.PI * 2 / 3;

	public ChocolateAura() {
		super(outward(0.03, 0.06).spinning(1.4).upward(0.03, 0.06).slowdown(0.94).lasting(10, 15).gravity(0.035));
		around(
				ribbon(MILK, 0),
				ribbon(DARK, THIRD_OF_A_TURN),
				ribbon(COCOA, 2 * THIRD_OF_A_TURN),
				ring(DUST)
						.colours(DARK, COCOA)
						.amount(1).spin(0.09).climb(0.055)
						.radius(1.3, 1.5).height(0.45, 0.6)
						.life(14, 20).size(0.16, 0.22),
				ring(FIREWORK)
						.colours(GOLD, LIGHT_GOLD)
						.amount(1.2).spin(0.09).climb(0.055)
						.radius(1.3, 1.5).height(0.6, 1.4)
						.life(4, 8).size(0.05, 0.05),
				rain(STILL_DROP)
						.colours(DARK, MILK)
						.amount(2.5).speed(0.02).slowdown(0.99).gravity(0.012)
						.radius(1.9, 2.6).height(2.2, 2.6)
						.life(22, 30).size(0.07, 0.07),
				rise(STILL_SPLASH)
						.colours(DARK, MILK)
						.amount(1.2).speed(0.04, 0.08).slowdown(0.95).gravity(0.03)
						.radius(1.9, 2.6).height(0.1, 0.1)
						.life(6, 9).size(0.08, 0.08));
		leaving(
				trail(STILL_SPLASH)
						.colours(DARK, MILK)
						.amount(5).speedKept(1.2).slowdown(0.94).gravity(0.04)
						.life(9, 13).size(0.09, 0.09),
				trail(FIREWORK)
						.colours(GOLD, LIGHT_GOLD)
						.amount(4).speedKept(1.6)
						.life(6, 10).size(0.07, 0.07));
	}

	private static AuraLayer ribbon(int colour, double startAngle) {
		return arms(DUST)
				.colours(colour)
				.amount(2.6).arms(1).startAngle(startAngle).wobble(0.2)
				.spinAfterwards(0.09).climb(0.055)
				.radius(1.3, 1.5).height(0.45, 0.6)
				.life(22, 28).size(0.08, 0.11);
	}
}
