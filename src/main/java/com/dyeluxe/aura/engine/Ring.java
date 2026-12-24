package com.dyeluxe.aura.engine;

import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class Ring {
	private static final double FLOOR_GAP = 0.1;
	private static final int FASTER_AFTER_TICK = 25;
	private static final double FASTER_PER_TICK = 0.09;

	@FunctionalInterface
	public interface Trail {
		void spawn(Vec3 position, Vec3 speed);
	}

	private final List<RingParticle> particles = new ArrayList<>();
	private final List<RingParticle> flung = new ArrayList<>();
	private Vec3 centre = Vec3.ZERO;
	private double spinBoost = 1;

	public static double spinBoost(int tick) {
		return 1 + Math.max(0, tick - FASTER_AFTER_TICK) * FASTER_PER_TICK;
	}

	public Vec3 point(RingSpot spot) {
		double sideways = Math.cos(spot.angle()) * spot.radius();
		double forwards = Math.sin(spot.angle()) * spot.radius();
		return centre.add(sideways, spot.height(), forwards);
	}

	public RingParticle swirl(Particle particle, int life, RingSpot spot, double spin, double climb) {
		return keep(RingParticle.swirling(particle, life, spot, spin, climb));
	}

	public RingParticle drift(Particle particle, int life, Vec3 position, Vec3 speed, double slowdown) {
		return keep(RingParticle.drifting(particle, life, position, speed, slowdown));
	}

	public void leaveTrails(int count, double speedKept, Trail trail) {
		flung.clear();
		for (RingParticle particle : particles) {
			if (particle.wasFlung()) flung.add(particle);
		}
		if (flung.isEmpty()) return;
		for (int number = 0; number < count; number++) {
			flung.get(AuraRandom.below(flung.size())).leaveTrail(trail, speedKept);
		}
	}

	void moveTo(Vec3 newCentre) {
		centre = newCentre;
	}

	void windUp(int tick) {
		spinBoost = spinBoost(tick);
	}

	void fling(Fling fling) {
		for (RingParticle particle : particles) particle.fling(centre, fling);
	}

	void advance() {
		Vec3 middle = centre;
		double floor = middle.y + FLOOR_GAP;
		double boost = spinBoost;
		particles.removeIf(particle -> !particle.advance(middle, floor, boost));
	}

	void clear() {
		for (RingParticle particle : particles) particle.remove();
		particles.clear();
		flung.clear();
		spinBoost = 1;
	}

	private RingParticle keep(RingParticle particle) {
		if (particle.exists()) particles.add(particle);
		return particle;
	}
}
