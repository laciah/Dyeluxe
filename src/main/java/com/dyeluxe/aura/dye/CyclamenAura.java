package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.FinaleLayer.finale;
import static com.dyeluxe.aura.layered.SpriteLook.CHERRY;
import static com.dyeluxe.aura.layered.SpriteLook.EFFECT;
import static com.dyeluxe.aura.layered.SpriteLook.FLASH;
import static com.dyeluxe.aura.layered.SpriteLook.SPELL;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class CyclamenAura extends LayeredAura {
	private static final int CYCLAMEN = 0xF56FA1;
	private static final int LIGHT_PINK = 0xFFA0C8;
	private static final int DARK_PINK = 0xD2467D;
	private static final int UNTINTED = 0xFFFFFF;
	private static final int PALE_PINK = 0xFFAACD;
	private static final int FLASH_PINK = 0xFF96C8;

	public CyclamenAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(SPELL)
						.colours(CYCLAMEN, LIGHT_PINK, DARK_PINK)
						.amount(5).spin(0.08).climb(0.068).shrink(1.012)
						.radius(0.95, 1.2).height(0.05, 0.7)
						.life(18, 26).size(0.09, 0.11),
				ring(CHERRY)
						.colours(UNTINTED)
						.amount(1.2).spin(0.08).climb(0.068).shrink(1.012)
						.radius(1, 1.3).height(0.05, 0.7)
						.life(18, 26).size(0.08, 0.1));
		leaving(
				trail(EFFECT)
						.colours(PALE_PINK, CYCLAMEN)
						.amount(8).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
		endingWith(
				finale(FLASH)
						.colours(FLASH_PINK)
						.count(3)
						.radius(1.1, 1.5).height(0.3, 1.6)
						.life(6).size(0.3, 0.36).opacity(0.7));
	}
}
