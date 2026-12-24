package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.DUST;
import static com.dyeluxe.aura.layered.GameLook.END_ROD;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class PureBlackAura extends LayeredAura {
	private static final int BLACK = 0x16161A;
	private static final int DEEP_BLACK = 0x0A0A0C;
	private static final int GREY = 0x3E3E46;
	private static final int WHITE = 0xFFFFFF;

	public PureBlackAura() {
		super(outward(0.04, 0.08).spinning(1.6).upward(0.01, 0.04).slowdown(0.93).lasting(8, 12).gravity(0.01));
		around(
				ring(DUST)
						.colours(BLACK, BLACK, DEEP_BLACK, GREY)
						.amount(7).spin(0.09).climb(0.05)
						.radius(1.25, 1.6).height(0.5, 0.9)
						.life(20, 26).size(0.08, 0.12),
				ring(DUST)
						.colours(BLACK)
						.amount(1.5).spin(0.09).climb(0.05)
						.radius(1.3, 1.6).height(0.5, 0.9)
						.life(12, 18).size(0.15, 0.2),
				ring(END_ROD)
						.colours(WHITE)
						.amount(1.5).spin(-0.06).climb(-0.04).burstSpin(1.4)
						.radius(1.9, 2.3).height(2.0, 2.3)
						.life(18, 24).size(0.06, 0.06));
		leaving(
				trail(END_ROD)
						.colours(WHITE)
						.amount(7).speedKept(1.6)
						.life(6, 12).size(0.06, 0.06),
				trail(DUST)
						.colours(BLACK)
						.amount(8).speedKept(1.2)
						.life(6, 12).size(0.16, 0.24));
	}
}
