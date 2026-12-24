package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.CLOUD;
import static com.dyeluxe.aura.layered.GameLook.DUST;
import static com.dyeluxe.aura.layered.GameLook.END_ROD;
import static com.dyeluxe.aura.layered.GameLook.STILL_GLOW;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class PureWhiteAura extends LayeredAura {
	private static final int WHITE = 0xFFFFFF;
	private static final int CREAM = 0xF6F4EC;
	private static final int SILVER = 0xCDD0DA;

	public PureWhiteAura() {
		super(outward(0.04, 0.08).spinning(1.6).upward(0.01, 0.04).slowdown(0.93).lasting(8, 12).gravity(0.005));
		around(
				ring(DUST)
						.colours(WHITE, WHITE, CREAM, SILVER)
						.amount(7).spin(0.09).climb(0.05)
						.radius(1.25, 1.6).height(0.5, 0.9)
						.life(20, 26).size(0.06, 0.1),
				ring(END_ROD)
						.colours(WHITE)
						.amount(2.5).spin(0.09).climb(0.055).burstSpin(1.8)
						.radius(1.2, 1.5).height(0.6, 1.0)
						.life(18, 24).size(0.06, 0.06),
				ring(STILL_GLOW)
						.colours(WHITE, CREAM)
						.amount(1).spin(0.03).climb(0.005)
						.radius(2.0, 2.5).height(1.2, 2.0)
						.life(16, 22).size(0.1, 0.1));
		leaving(
				trail(CLOUD)
						.colours(WHITE)
						.amount(3).speedKept(1).rise(0.02)
						.life(9, 9).size(0.22, 0.32).opacity(0.45),
				trail(END_ROD)
						.colours(WHITE)
						.amount(7).speedKept(1.6)
						.life(6, 12).size(0.06, 0.06));
	}
}
