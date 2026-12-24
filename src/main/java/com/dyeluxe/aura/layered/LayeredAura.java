package com.dyeluxe.aura.layered;

import com.dyeluxe.aura.engine.AuraRandom;
import com.dyeluxe.aura.engine.DyeAura;
import com.dyeluxe.aura.engine.Fling;
import com.dyeluxe.aura.engine.Ring;
import com.dyeluxe.aura.engine.RingParticle;
import com.dyeluxe.aura.engine.RingSpot;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.dyeluxe.aura.engine.AuraRandom.angle;
import static com.dyeluxe.aura.engine.AuraRandom.below;
import static com.dyeluxe.aura.engine.AuraRandom.between;
import static com.dyeluxe.aura.engine.AuraRandom.pick;

public abstract class LayeredAura extends DyeAura {
	private static final double FULL_TURN = Math.PI * 2;
	private static final double HALO_TURN_PER_TICK = 0.13;
	private static final Vec3 FINALE_SPEED = new Vec3(0, 0.01, 0);
	private static final double FINALE_SLOWDOWN = 0.9;

	private List<AuraLayer> layers = List.of();
	private List<TrailLayer> trails = List.of();
	private List<FinaleLayer> finales = List.of();

	protected LayeredAura(Fling fling) {
		super(fling);
	}

	protected final void around(AuraLayer... newLayers) {
		layers = List.of(newLayers);
	}

	protected final void leaving(TrailLayer... newTrails) {
		trails = List.of(newTrails);
	}

	protected final void endingWith(FinaleLayer... newFinales) {
		finales = List.of(newFinales);
	}

	@Override
	protected void prepare(Vec3 position) {
		for (AuraLayer layer : layers) layer.look.load(particles, position);
		for (TrailLayer trail : trails) trail.look.load(particles, position);
		for (FinaleLayer finale : finales) finale.look.load(particles, position);
	}

	@Override
	protected void animate() {
		if (tick != BURST_TICK) return;
		for (FinaleLayer finale : finales) spawnFinale(finale);
	}

	@Override
	protected void spawn() {
		for (AuraLayer layer : layers) {
			switch (layer.shape) {
				case RING -> spawnRing(layer);
				case ARMS -> spawnArms(layer);
				case HALO -> spawnHalo(layer);
				case RISE -> spawnDrifting(layer, 1);
				case RAIN -> spawnDrifting(layer, -1);
			}
		}
	}

	private void spawnRing(AuraLayer layer) {
		int count = spawnCount(layer.amount);
		for (int number = 0; number < count; number++) spawnCircling(layer, AuraRandom.angle(), layer.spin);
	}

	private void spawnArms(AuraLayer layer) {
		double turned = tick * layer.spin * Ring.spinBoost(tick);
		int count = spawnCount(layer.amount);
		for (int number = 0; number < count; number++) {
			double armAngle = AuraRandom.below(layer.arms) * FULL_TURN / layer.arms;
			double wobble = AuraRandom.between(-layer.wobble, layer.wobble);
			spawnCircling(layer, layer.startAngle + armAngle + turned + wobble, layer.spinAfterwards);
		}
	}

	private void spawnHalo(AuraLayer layer) {
		if (tick % layer.everyTicks != 0) return;
		double turned = tick * HALO_TURN_PER_TICK;
		for (int dot = 0; dot < layer.dots; dot++) {
			spawnCircling(layer, dot * FULL_TURN / layer.dots + turned, layer.spin);
		}
	}

	private void spawnCircling(AuraLayer layer, double angle, double spin) {
		RingSpot spot = new RingSpot(angle, layer.radius.random(), layer.height.random());
		int life = spawnLife(layer.life);
		int colour = layer.coloursFromInside ? colourAt(layer, spot.radius()) : AuraRandom.pick(layer.colours);
		Particle particle = layer.look.make(particles, ring.point(spot), layer.size.random(), life, colour);
		RingParticle circling = ring.swirl(particle, life, spot, spin, layer.climb);
		circling.shrink(layer.shrink).burstSpin(layer.burstSpin);
		setOpacity(circling, layer.opacity);
	}

	private static int colourAt(AuraLayer layer, double radius) {
		double fromInside = (radius - layer.radius.from()) / (layer.radius.to() - layer.radius.from());
		int index = (int) (fromInside * layer.colours.length);
		return layer.colours[Math.min(index, layer.colours.length - 1)];
	}

	private void spawnDrifting(AuraLayer layer, int upOrDown) {
		int count = spawnCount(layer.amount);
		for (int number = 0; number < count; number++) {
			RingSpot spot = new RingSpot(AuraRandom.angle(), layer.radius.random(), layer.height.random());
			Vec3 position = ring.point(spot);
			double sideways = Math.cos(spot.angle()) * layer.outward;
			double forwards = Math.sin(spot.angle()) * layer.outward;
			Vec3 speed = new Vec3(sideways, upOrDown * layer.speed.random(), forwards);
			int life = spawnLife(layer.life);
			int colour = AuraRandom.pick(layer.colours);
			Particle particle = layer.look.make(particles, position, layer.size.random(), life, colour);
			RingParticle drifting = ring.drift(particle, life, position, speed, layer.slowdown).gravity(layer.gravity);
			setOpacity(drifting, layer.opacity);
		}
	}

	@Override
	protected void leaveTrails() {
		for (TrailLayer layer : trails) {
			ring.leaveTrails(trailCount(layer.amount), layer.speedKept, (position, speed) -> spawnTrail(layer, position, speed));
		}
	}

	private void spawnTrail(TrailLayer layer, Vec3 position, Vec3 flungSpeed) {
		Vec3 speed = new Vec3(flungSpeed.x, layer.rise.orElse(flungSpeed.y), flungSpeed.z);
		int life = (int) layer.life.random();
		int colour = AuraRandom.pick(layer.colours);
		Particle particle = layer.look.make(particles, position, layer.size.random(), life, colour);
		RingParticle trail = ring.drift(particle, life, position, speed, layer.slowdown).gravity(layer.gravity);
		setOpacity(trail, layer.opacity);
	}

	private void spawnFinale(FinaleLayer layer) {
		for (int number = 0; number < layer.count; number++) {
			Vec3 position = ring.point(new RingSpot(AuraRandom.angle(), layer.radius.random(), layer.height.random()));
			int colour = AuraRandom.pick(layer.colours);
			Particle particle = layer.look.make(particles, position, layer.size.random(), layer.life, colour);
			setOpacity(ring.drift(particle, layer.life, position, FINALE_SPEED, FINALE_SLOWDOWN), layer.opacity);
		}
	}

	private static void setOpacity(RingParticle particle, double opacity) {
		if (opacity > 0) particle.opacity(opacity);
	}
}
