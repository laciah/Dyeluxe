package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.rain;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.CLOUD;
import static com.dyeluxe.aura.layered.GameLook.POTION;
import static com.dyeluxe.aura.layered.GameLook.STILL_DROP;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class SangriaAura extends LayeredAura {
	private static final int SANGRIA = 0xD40808;
	private static final int WINE = 0x960A16;
	private static final int DEEP_WINE = 0x5F040E;
	private static final int LIGHT_RED = 0xFF4646;
	private static final int DARK_RED = 0xB4001E;

	public SangriaAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.01, 0.03).slowdown(0.92).lasting(8, 12));
		around(
				ring(CLOUD)
						.coloursFromInside(SANGRIA, WINE, DEEP_WINE)
						.amount(7).spin(0.06).climb(0.02)
						.radius(1.3, 2.1).height(0.5, 1.2)
						.life(18, 26).size(0.18, 0.3).opacity(0.45),
				ring(POTION)
						.colours(SANGRIA, LIGHT_RED, DARK_RED)
						.amount(4).spin(0.08).climb(0.05).shrink(0.986)
						.radius(1.3, 1.7).height(0.5, 0.9)
						.life(18, 24).size(0.08, 0.1),
				rain(STILL_DROP)
						.colours(SANGRIA)
						.amount(1.2).speed(0.02).gravity(0.03)
						.radius(1.1, 1.6).height(2.4, 2.8)
						.life(12, 18).size(0.07, 0.07));
		leaving(
				trail(CLOUD)
						.colours(SANGRIA, WINE)
						.amount(3).speedKept(1).rise(0.02)
						.life(9, 9).size(0.22, 0.32).opacity(0.4),
				trail(POTION)
						.colours(SANGRIA, LIGHT_RED)
						.amount(6).speedKept(1.6)
						.life(7, 11).size(0.09, 0.09));
	}
}
