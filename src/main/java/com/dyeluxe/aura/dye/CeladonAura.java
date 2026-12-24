package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.GameLook.CLOUD;
import static com.dyeluxe.aura.layered.GameLook.FIREWORK;
import static com.dyeluxe.aura.layered.GameLook.STILL_GLOW;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class CeladonAura extends LayeredAura {
	private static final int LIGHT = 0xD6F0D6;
	private static final int CELADON = 0xACE1AF;
	private static final int DEEP = 0x78AF80;
	private static final int SHINE = 0xECFFEE;

	public CeladonAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.01, 0.03).slowdown(0.92).lasting(8, 12));
		around(
				ring(CLOUD)
						.coloursFromInside(LIGHT, CELADON, DEEP)
						.amount(8).spin(0.05).climb(0.005)
						.radius(1.3, 2.2).height(0.5, 1.6)
						.life(18, 26).size(0.18, 0.3).opacity(0.45),
				ring(STILL_GLOW)
						.colours(SHINE, LIGHT)
						.amount(1.8).spin(0.05)
						.radius(1.4, 2.0).height(0.6, 1.8)
						.life(5, 9).size(0.06, 0.08),
				rise(FIREWORK)
						.colours(CELADON, DEEP)
						.amount(1.2).speed(0.03)
						.radius(1.4, 1.9).height(0.7, 0.7)
						.life(12, 18).size(0.07, 0.07));
		leaving(
				trail(CLOUD)
						.colours(LIGHT, SHINE)
						.amount(3).speedKept(1).rise(0.02)
						.life(9, 9).size(0.22, 0.32).opacity(0.4),
				trail(STILL_GLOW)
						.colours(SHINE, LIGHT)
						.amount(5).speedKept(1.6)
						.life(6, 10).size(0.07, 0.07));
	}
}
