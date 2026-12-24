package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.rain;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.GameLook.CLOUD;
import static com.dyeluxe.aura.layered.GameLook.END_ROD;
import static com.dyeluxe.aura.layered.GameLook.FIREWORK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class IcebergAura extends LayeredAura {
	private static final int WHITE_MIST = 0xECF6FF;
	private static final int PALE_MIST = 0xB0D8F6;
	private static final int BLUE_MIST = 0x6EA5E1;
	private static final int SNOW = 0xF0F8FF;
	private static final int ICE = 0xA8DAF4;
	private static final int LIGHT_BLUE = 0x96CDFA;
	private static final int BLUE = 0x5A96E1;

	public IcebergAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.01, 0.03).slowdown(0.92).lasting(8, 12));
		around(
				ring(CLOUD)
						.coloursFromInside(WHITE_MIST, PALE_MIST, BLUE_MIST)
						.amount(8).spin(0.05).climb(0.004)
						.radius(1.3, 2.2).height(0.5, 1.5)
						.life(18, 26).size(0.18, 0.3).opacity(0.42),
				rain(FIREWORK)
						.colours(WHITE_MIST, ICE)
						.amount(2).speed(0.045).slowdown(1)
						.radius(1.3, 2.0).height(2.0, 2.6)
						.life(18, 26).size(0.06, 0.06),
				rise(END_ROD)
						.colours(LIGHT_BLUE, BLUE)
						.amount(1.2).speed(0.035)
						.radius(1.4, 1.9).height(0.6, 0.6)
						.life(10, 16).size(0.07, 0.07));
		leaving(
				trail(CLOUD)
						.colours(SNOW)
						.amount(3).speedKept(1).rise(0.02)
						.life(9, 9).size(0.22, 0.32).opacity(0.4),
				trail(FIREWORK)
						.colours(WHITE_MIST, ICE)
						.amount(6.5).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
	}
}
