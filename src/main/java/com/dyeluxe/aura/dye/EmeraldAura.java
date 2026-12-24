package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.halo;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.GLINT;
import static com.dyeluxe.aura.layered.SpriteLook.GLITTER;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class EmeraldAura extends LayeredAura {
	private static final int UNTINTED = 0xFFFFFF;
	private static final int MINT = 0x96F0B4;
	private static final int PALE_MINT = 0xDCFFE6;
	private static final int EMERALD = 0x50C878;
	private static final int LIGHT_EMERALD = 0x78E6A0;

	public EmeraldAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GLINT)
						.colours(UNTINTED)
						.amount(7).spin(0.07).climb(0.06)
						.radius(1.4, 1.6).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				halo(GLITTER)
						.colours(MINT, PALE_MINT, EMERALD)
						.dots(12).everyTicks(5)
						.spin(0.02).climb(0.085)
						.radius(1.15, 1.2).height(0.05, 0.05)
						.life(22, 24).size(0.06, 0.07),
				ring(SPARK)
						.colours(LIGHT_EMERALD)
						.amount(1.2).spin(0.07)
						.radius(1.2, 1.6).height(0.05, 1.7)
						.life(6, 9).size(0.07, 0.08));
		leaving(
				trail(SPARK)
						.colours(LIGHT_EMERALD, PALE_MINT)
						.amount(10).speedKept(1.7)
						.life(6, 11).size(0.06, 0.09));
	}
}
