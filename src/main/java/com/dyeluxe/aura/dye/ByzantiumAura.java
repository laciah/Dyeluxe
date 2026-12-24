package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.FinaleLayer.finale;
import static com.dyeluxe.aura.layered.SpriteLook.ENCHANTED_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.FLASH;
import static com.dyeluxe.aura.layered.SpriteLook.GALACTIC;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class ByzantiumAura extends LayeredAura {
	private static final int BRIGHT_BYZANTIUM = 0x964687;
	private static final int ORCHID = 0xBE78AF;
	private static final int BYZANTIUM = 0x702963;
	private static final int GOLD = 0xFFD764;
	private static final int PALE_GOLD = 0xFFF0AA;
	private static final int LILAC = 0xC88CD2;

	public ByzantiumAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GALACTIC)
						.colours(BRIGHT_BYZANTIUM, ORCHID, BYZANTIUM)
						.amount(6).spin(0.06).climb(0.06)
						.radius(1.35, 1.6).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.09),
				ring(ENCHANTED_HIT)
						.colours(GOLD, PALE_GOLD)
						.amount(1.6).spin(0.06).climb(0.01)
						.radius(1.35, 1.6).height(0.05, 1.7)
						.life(8, 12).size(0.08, 0.1));
		leaving(
				trail(SPARK)
						.colours(GOLD, ORCHID)
						.amount(8).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
		endingWith(
				finale(FLASH)
						.colours(LILAC)
						.count(4)
						.radius(1.1, 1.5).height(0.3, 1.6)
						.life(6).size(0.3, 0.38).opacity(0.8));
	}
}
