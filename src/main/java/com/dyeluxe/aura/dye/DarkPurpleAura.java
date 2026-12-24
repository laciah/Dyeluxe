package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.layered.LayeredAura;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.AuraLayer.rise;
import static com.dyeluxe.aura.layered.FinaleLayer.finale;
import static com.dyeluxe.aura.layered.SpriteLook.EXPLOSION;
import static com.dyeluxe.aura.layered.SpriteLook.GENERIC;
import static com.dyeluxe.aura.layered.SpriteLook.OMINOUS;
import static com.dyeluxe.aura.layered.SpriteLook.SPARK;
import static com.dyeluxe.aura.layered.SpriteLook.SPELL;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class DarkPurpleAura extends LayeredAura {
	private static final int DARK_PURPLE = 0x301934;
	private static final int PLUM = 0x462850;
	private static final int VIOLET = 0x965ABE;
	private static final int DEEP_VIOLET = 0x6E3C96;
	private static final int LILAC = 0xC896E6;
	private static final int GRAPE = 0x5A326E;

	public DarkPurpleAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.01, 0.04).slowdown(0.92).lasting(8, 12));
		around(
				ring(GENERIC)
						.colours(DARK_PURPLE, PLUM)
						.amount(4).spin(0.08).climb(0.06)
						.radius(1.25, 1.55).height(0.05, 0.8)
						.life(18, 26).size(0.1, 0.13),
				ring(OMINOUS)
						.colours(VIOLET, DEEP_VIOLET)
						.amount(1.4).spin(0.08).climb(0.01)
						.radius(1.2, 1.55).height(0.05, 1.7)
						.life(10, 14).size(0.16, 0.2),
				rise(SPELL)
						.colours(VIOLET)
						.amount(0.9).speed(0.035)
						.radius(1.1, 1.6).height(0.2, 1)
						.life(14, 22).size(0.07, 0.09));
		leaving(
				trail(SPARK)
						.colours(VIOLET, LILAC)
						.amount(6).speedKept(1.6)
						.life(6, 11).size(0.06, 0.09));
		endingWith(
				finale(EXPLOSION)
						.colours(GRAPE)
						.count(5)
						.radius(1.1, 1.5).height(0.3, 1.6)
						.life(12).size(0.26, 0.34));
	}
}
