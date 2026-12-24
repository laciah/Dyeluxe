package com.dyeluxe.aura.engine;

import com.dyeluxe.mixin.SingleQuadParticleAccessor;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.world.phys.Vec3;

public final class RingParticle {
	private static final Range TRAIL_UPWARD = new Range(0.03, 0.1);
	private static final double FADES_OUT_IN_LAST = 0.3;
	private static final float ALWAYS_SOLID = -1;

	private final Particle particle;
	private int life;
	private int age;
	private boolean swirling;
	private boolean flung;

	private double angle;
	private double radius;
	private double height;
	private double spin;
	private double climb;
	private double shrink = 1;
	private double burstSpin;

	private Vec3 position = Vec3.ZERO;
	private Vec3 speed = Vec3.ZERO;
	private double slowdown;
	private double gravity;
	private float opacity = ALWAYS_SOLID;

	private RingParticle(Particle particle, int life) {
		this.particle = particle;
		this.life = life;
	}

	static RingParticle swirling(Particle particle, int life, RingSpot spot, double spin, double climb) {
		RingParticle swirling = new RingParticle(particle, life);
		swirling.swirling = true;
		swirling.angle = spot.angle();
		swirling.radius = spot.radius();
		swirling.height = spot.height();
		swirling.spin = spin;
		swirling.climb = climb;
		return swirling;
	}

	static RingParticle drifting(Particle particle, int life, Vec3 position, Vec3 speed, double slowdown) {
		RingParticle drifting = new RingParticle(particle, life);
		drifting.position = position;
		drifting.speed = speed;
		drifting.slowdown = slowdown;
		return drifting;
	}

	public RingParticle shrink(double perTick) {
		shrink = perTick;
		return this;
	}

	public RingParticle gravity(double perTick) {
		gravity = perTick;
		return this;
	}

	public RingParticle opacity(double amount) {
		opacity = (float) amount;
		return this;
	}

	public RingParticle burstSpin(double timesFaster) {
		burstSpin = timesFaster;
		return this;
	}

	public void hoverAt(double newHeight) {
		if (!flung) height = newHeight;
	}

	public boolean exists() {
		return particle != null;
	}

	public boolean isCircling() {
		return particle.isAlive() && !flung;
	}

	public RingSpot above(double distance) {
		return new RingSpot(angle, radius, height + distance);
	}

	boolean wasFlung() {
		return flung;
	}

	void fling(Vec3 centre, Fling fling) {
		if (!swirling) return;
		double timesFaster = burstSpin != 0 ? burstSpin : fling.spin();
		double outward = fling.outward().random();
		double around = timesFaster * spin * radius;
		double cos = Math.cos(angle);
		double sin = Math.sin(angle);
		position = onCircle(centre);
		speed = new Vec3(cos * outward - sin * around, fling.upward().random(), sin * outward + cos * around);
		slowdown = fling.slowdown();
		gravity = fling.gravity();
		life = Math.min(life, age + (int) fling.life().random());
		swirling = false;
		flung = true;
	}

	void leaveTrail(Ring.Trail trail, double speedKept) {
		trail.spawn(position, new Vec3(speed.x * speedKept, TRAIL_UPWARD.random(), speed.z * speedKept));
	}

	boolean advance(Vec3 centre, double floor, double spinBoost) {
		if (!particle.isAlive()) return false;
		if (swirling) circle(centre, spinBoost);
		else drift();
		if (particle instanceof SpriteParticle sprite) sprite.showFrame(age, life);
		particle.setPos(position.x, Math.max(floor, position.y), position.z);
		if (opacity >= 0 && particle instanceof SingleQuadParticle quad) fade(quad);
		age++;
		if (age < life) return true;
		particle.remove();
		return false;
	}

	void remove() {
		particle.remove();
	}

	private void circle(Vec3 centre, double spinBoost) {
		angle += spin * spinBoost;
		height += climb;
		radius *= shrink;
		position = onCircle(centre);
	}

	private Vec3 onCircle(Vec3 centre) {
		return centre.add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
	}

	private void drift() {
		Vec3 falling = speed.add(0, -gravity, 0);
		position = position.add(falling);
		speed = falling.scale(slowdown);
	}

	private void fade(SingleQuadParticle quad) {
		double timeLeft = 1 - (age + 1) / (double) life;
		double visible = Math.min(1, Math.max(0, timeLeft / FADES_OUT_IN_LAST));
		((SingleQuadParticleAccessor) quad).dyeluxe$setAlpha((float) (opacity * visible));
	}
}
