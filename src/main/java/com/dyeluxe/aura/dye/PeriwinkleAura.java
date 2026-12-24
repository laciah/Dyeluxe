package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.DUST;
import static com.dyeluxe.aura.layered.GameLook.END_ROD;
import static com.dyeluxe.aura.layered.GameLook.LETTER;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class PeriwinkleAura extends LayeredAura {
	private static final int PERIWINKLE = 0xCCCCFF;
	private static final int PALE = 0xEEEEFF;
	private static final int LILAC = 0xB9A5F5;
	private static final int BLUE = 0x9696EB;

	public PeriwinkleAura() {
		super(outward(0.04, 0.07).spinning(1.4).upward(0.02, 0.06).slowdown(0.92).lasting(8, 12));
		around(
				ring(LETTER)
						.colours(PERIWINKLE, LILAC, PALE)
						.amount(8.5).spin(0.07).climb(0.045).shrink(0.985)
						.radius(1.4, 1.8).height(0.5, 0.9)
						.life(18, 24).size(0.06, 0.08),
				ring(DUST)
						.colours(BLUE, PERIWINKLE)
						.amount(4.5).spin(0.04).burstSpin(2.2)
						.radius(1.48, 1.72).height(0.8, 1.0)
						.life(14, 20).size(0.08, 0.11));
		leaving(
				trail(END_ROD)
						.colours(PERIWINKLE, PALE)
						.amount(8.5).speedKept(1.6)
						.life(6, 12).size(0.06, 0.06));
	}
}
