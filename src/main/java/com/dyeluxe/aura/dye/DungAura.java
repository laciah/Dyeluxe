package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class DungAura extends LayeredAura {
	private static final int DUNG = 0x4F2A2A;
	private static final int BROWN = 0x6E4632;
	private static final int LIGHT_BROWN = 0x8C6446;
	private static final int ALMOST_BLACK = 0x281612;

	public DungAura() {
		super(outward(0.04, 0.07).spinning(2.2).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(DUNG, BROWN, LIGHT_BROWN)
						.amount(10).spin(0.18).climb(0.088).shrink(1.04)
						.radius(0.4, 0.55).height(0, 0.1)
						.life(20, 24).size(0.09, 0.12),
				ring(GENERIC)
						.colours(ALMOST_BLACK)
						.amount(3).spin(0.2).climb(0.088).shrink(1.04)
						.radius(0.4, 0.55).height(0, 0.1)
						.life(20, 24).size(0.05, 0.06));
		leaving(
				trail(GENERIC)
						.colours(BROWN, DUNG)
						.amount(8).speedKept(1.4)
						.life(6, 11).size(0.08, 0.1));
	}
}
