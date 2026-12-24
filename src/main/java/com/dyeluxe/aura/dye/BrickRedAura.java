package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.SpriteLook.FIRE;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.LAVA;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class BrickRedAura extends LayeredAura {
	private static final int BRICK_RED = 0xCB4154;
	private static final int DARK_BRICK = 0xAA2D3C;
	private static final int LIGHT_BRICK = 0xE16469;
	private static final int UNTINTED = 0xFFFFFF;

	public BrickRedAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(BRICK_RED, DARK_BRICK, LIGHT_BRICK)
						.amount(7).spin(0.06).climb(0.06)
						.radius(1.3, 1.6).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.12),
				rise(FIRE)
						.colours(UNTINTED)
						.amount(1.1).speed(0.05)
						.radius(1.2, 1.6).height(0.1, 0.9)
						.life(10, 14).size(0.07, 0.09),
				rise(LAVA)
						.colours(UNTINTED)
						.amount(0.4).speed(0.12).gravity(0.012)
						.radius(1.1, 1.5).height(0.1, 0.6)
						.life(14, 18).size(0.07, 0.09));
		leaving(
				trail(FIRE)
						.colours(UNTINTED)
						.amount(6).speedKept(1.4)
						.life(6, 11).size(0.06, 0.08));
	}
}
