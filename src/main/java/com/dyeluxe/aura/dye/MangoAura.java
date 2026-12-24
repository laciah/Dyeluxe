package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.SPLASH;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class MangoAura extends LayeredAura {
	private static final int MANGO = 0xFDBE02;
	private static final int ORANGE = 0xFF961E;
	private static final int YELLOW = 0xFFDC5A;
	private static final int LIGHT_YELLOW = 0xFFDC64;
	private static final int AMBER = 0xFFAA28;
	private static final int JUICE_ORANGE = 0xFFB41E;
	private static final int JUICE_YELLOW = 0xFFD250;

	public MangoAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.02, 0.07).slowdown(0.92).lasting(8, 12).gravity(0.025));
		around(
				ring(GENERIC)
						.colours(MANGO, ORANGE, YELLOW)
						.amount(9).spin(0.09).climb(0.06)
						.radius(1.2, 1.5).height(0.05, 0.8)
						.life(18, 26).size(0.08, 0.12),
				rise(GLOW)
						.colours(LIGHT_YELLOW, AMBER)
						.amount(2).speed(0.045)
						.radius(1.1, 1.6).height(0.1, 0.9)
						.life(12, 18).size(0.06, 0.08));
		leaving(
				trail(SPLASH)
						.colours(JUICE_ORANGE, JUICE_YELLOW)
						.amount(7).speedKept(1.4).gravity(0.04)
						.life(9, 13).size(0.08, 0.1));
	}
}
