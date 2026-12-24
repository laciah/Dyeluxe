package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.rain;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.FinaleLayer.finale;
import static com.dyeluxe.aura.layered.SpriteLook.FLASH;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.GOLD_HEART;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class TreasureAura extends LayeredAura {
	private static final int TREASURE = 0xFCD12A;
	private static final int PALE_GOLD = 0xFFEB8C;
	private static final int UNTINTED = 0xFFFFFF;
	private static final int LIGHT_GOLD = 0xFFE678;
	private static final int BRIGHT_GOLD = 0xFFDC5A;
	private static final int GOLD_WHITE = 0xFFF5B4;
	private static final int FLASH_GOLD = 0xFFD750;

	public TreasureAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				rain(GLOW)
						.colours(TREASURE, PALE_GOLD)
						.amount(1.6).speed(0.04).gravity(0.006)
						.radius(0.8, 1.8).height(1.75, 1.95)
						.life(22, 30).size(0.07, 0.09),
				rain(GOLD_HEART)
						.colours(UNTINTED)
						.amount(0.4).speed(0.035)
						.radius(0.8, 1.6).height(1.75, 1.95)
						.life(22, 30).size(0.09, 0.1),
				ring(GLITTER)
						.colours(TREASURE, LIGHT_GOLD)
						.amount(4).spin(0.09).climb(0.06)
						.radius(1.3, 1.6).height(0.05, 0.8)
						.life(18, 26).size(0.06, 0.07));
		leaving(
				trail(SPARK)
						.colours(BRIGHT_GOLD, GOLD_WHITE)
						.amount(9).speedKept(1.8)
						.life(6, 11).size(0.06, 0.09));
		endingWith(
				finale(FLASH)
						.colours(FLASH_GOLD)
						.count(4)
						.radius(1.1, 1.5).height(0.3, 1.6)
						.life(6).size(0.3, 0.36).opacity(0.8));
	}
}
