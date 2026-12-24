package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.engine.AuraRandom;
import com.dyeluxe.aura.engine.Range;
import com.dyeluxe.aura.engine.Ring;
import com.dyeluxe.aura.engine.RingParticle;
import com.dyeluxe.aura.engine.RingSpot;
import com.dyeluxe.aura.layered.LayeredAura;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.CRIT;
import static com.dyeluxe.aura.layered.GameLook.WITCH;
import static com.dyeluxe.aura.layered.SpriteLook.SEVEN;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class ArchfiendAura extends LayeredAura {
	private static final int PURPLE = 0xAA00AA;
	private static final int MAGENTA = 0xC83CC8;
	private static final int VIOLET = 0x780096;
	private static final int CRIMSON = 0xAA0000;
	private static final int SCARLET = 0xE12323;
	private static final int[] SWEEP_COLOURS = {CRIMSON, SCARLET};
	private static final int[] STAR_COLOURS = {PURPLE, MAGENTA};

	private static final double FULL_TURN = Math.PI * 2;
	private static final int SEVENS = 7;
	private static final int TICKS_BETWEEN_SEVENS = 4;
	private static final double SEVEN_RADIUS = 1.9;
	private static final double SEVEN_HEIGHT = 1.45;
	private static final double SEVEN_SIZE = 0.26;
	private static final double SEVEN_SPIN = 0.035;
	private static final double SEVEN_BURST_SPIN = 2;
	private static final int SEVEN_LIFE_AFTER_BURST = 12;
	private static final double BOB_HEIGHT = 0.06;
	private static final double BOB_SPEED = 0.3;

	private static final int STARS_PER_SEVEN = 7;
	private static final double STAR_SIZE = 0.07;
	private static final double STAR_SLOWDOWN = 0.86;
	private static final Range STAR_SPEED = new Range(0.04, 0.08);
	private static final Range STAR_LIFE = new Range(6, 10);

	private static final int FIRST_SWEEP_TICK = 4;
	private static final Range SWEEP_BESIDE_LOOK = new Range(-1.1, 1.1);
	private static final Range SWEEP_RADIUS = new Range(2.1, 2.4);
	private static final Range SWEEP_HEIGHT = new Range(1.2, 1.8);
	private static final double SWEEP_SIZE = 0.75;
	private static final int SWEEP_LIFE = 8;
	private static final double SWEEP_SPIN = 0.12;
	private static final double SWEEP_BURST_SPIN = 1.2;

	private final List<RingParticle> sevens = new ArrayList<>();
	private double sevensAngle;

	public ArchfiendAura() {
		super(outward(0.04, 0.07).spinning(1.6).upward(0.02, 0.05).slowdown(0.93).lasting(8, 12).gravity(0.005));
		around(
				ring(WITCH)
						.colours(PURPLE, MAGENTA, VIOLET)
						.amount(5.5).spin(0.08).climb(0.05)
						.radius(1.25, 1.6).height(0.5, 0.9)
						.life(18, 24).size(0.07, 0.1));
		leaving(
				trail(CRIT)
						.colours(PURPLE, MAGENTA, CRIMSON)
						.amount(7).speedKept(1.6)
						.life(6, 11).size(0.07, 0.07));
	}

	@Override
	protected void prepare(Vec3 position) {
		super.prepare(position);
		SEVEN.load(particles, position);
	}

	@Override
	protected void reset() {
		sevensAngle = 0;
		sevens.clear();
	}

	@Override
	protected void animate() {
		super.animate();
		sevensAngle += SEVEN_SPIN * Ring.spinBoost(tick);
		int nextSeven = tick / TICKS_BETWEEN_SEVENS - 1;
		boolean timeForSeven = tick % TICKS_BETWEEN_SEVENS == 0 && nextSeven >= 0 && nextSeven < SEVENS;
		if (timeForSeven) spawnSeven(nextSeven);
		for (int index = 0; index < sevens.size(); index++) {
			double bob = Math.sin((tick + 1) * BOB_SPEED + index);
			sevens.get(index).hoverAt(SEVEN_HEIGHT + BOB_HEIGHT * bob);
		}
	}

	private void spawnSeven(int index) {
		RingSpot spot = new RingSpot(sevensAngle + index * FULL_TURN / SEVENS, SEVEN_RADIUS, SEVEN_HEIGHT);
		Vec3 position = ring.point(spot);
		int life = BURST_TICK - tick + SEVEN_LIFE_AFTER_BURST;
		Particle particle = SEVEN.make(particles, position, SEVEN_SIZE, life, PURPLE);
		RingParticle seven = ring.swirl(particle, life, spot, SEVEN_SPIN, 0).burstSpin(SEVEN_BURST_SPIN);
		if (seven.exists()) sevens.add(seven);
		for (int star = 0; star < STARS_PER_SEVEN; star++) spawnStar(position);
	}

	private void spawnStar(Vec3 position) {
		int life = (int) STAR_LIFE.random();
		Vec3 speed = AuraRandom.direction().scale(STAR_SPEED.random());
		Particle star = particles.ofType(ParticleTypes.CRIT, position, STAR_SIZE, life, AuraRandom.pick(STAR_COLOURS));
		ring.drift(star, life, position, speed, STAR_SLOWDOWN);
	}

	@Override
	protected void spawn() {
		super.spawn();
		if (tick >= FIRST_SWEEP_TICK) spawnSweep();
	}

	private void spawnSweep() {
		double angle = lookAngle() + SWEEP_BESIDE_LOOK.random();
		RingSpot spot = new RingSpot(angle, SWEEP_RADIUS.random(), SWEEP_HEIGHT.random());
		int colour = AuraRandom.pick(SWEEP_COLOURS);
		Particle sweep = particles.ofType(ParticleTypes.SWEEP_ATTACK, ring.point(spot), SWEEP_SIZE, SWEEP_LIFE, colour);
		ring.swirl(sweep, SWEEP_LIFE, spot, SWEEP_SPIN, 0).burstSpin(SWEEP_BURST_SPIN);
	}
}
