package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.SpriteLook.DETECTION;
import static com.dyeluxe.aura.layered.SpriteLook.ENCHANTED_HIT;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class NecronAura extends LayeredAura {
	private static final int NECRON = 0xE7413C;
	private static final int LIGHT_RED = 0xFF6E5A;
	private static final int DARK_RED = 0xBE2323;
	private static final int SALMON = 0xFF8C78;
	private static final int CORAL = 0xFF7864;
	private static final int UNTINTED = 0xFFFFFF;
	private static final int PEACH = 0xFFC8B4;

	public NecronAura() {
		super(outward(0.04, 0.07).spinning(2).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(NECRON, LIGHT_RED, DARK_RED)
						.amount(6).spin(0.11).climb(0.06)
						.radius(1.15, 1.35).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(GENERIC)
						.colours(NECRON, SALMON)
						.amount(6).spin(-0.1).climb(0.06)
						.radius(1.5, 1.7).height(0.05, 0.8)
						.life(18, 26).size(0.09, 0.11),
				ring(ENCHANTED_HIT)
						.colours(CORAL)
						.amount(1.8).spin(0.1)
						.radius(1.3, 1.6).height(0.05, 1.7)
						.life(8, 12).size(0.08, 0.09),
				ring(DETECTION)
						.colours(UNTINTED)
						.amount(1.2).spin(0.1)
						.radius(1.3, 1.6).height(0.05, 1.7)
						.life(10, 10).size(0.08, 0.09));
		leaving(
				trail(SPARK)
						.colours(LIGHT_RED, PEACH)
						.amount(10).speedKept(1.7)
						.life(6, 11).size(0.06, 0.09));
	}
}
