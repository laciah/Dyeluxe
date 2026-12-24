package com.dyeluxe.aura;

import com.dyeluxe.aura.engine.AuraStage;
import com.dyeluxe.mixin.ParticleAccessor;
import com.dyeluxe.mixin.ParticleEngineInvoker;
import com.dyeluxe.mixin.SingleQuadParticleAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class PreviewStage implements AuraStage {
	private static final int FULL = 255;

	private final List<Particle> particles = new ArrayList<>();
	private Vec3 origin = Vec3.ZERO;
	private boolean open;

	void open(Vec3 at) {
		origin = at;
		open = true;
	}

	void close() {
		open = false;
		particles.clear();
	}

	boolean isOpen() {
		return open;
	}

	void tick() {
		for (Particle particle : particles) {
			if (particle.isAlive()) particle.tick();
		}
		particles.removeIf(particle -> !particle.isAlive());
	}

	List<AuraDot> dots(float partial) {
		if (!open) return List.of();
		List<AuraDot> dots = new ArrayList<>(particles.size());
		for (Particle particle : particles) {
			if (!particle.isAlive() || !(particle instanceof SingleQuadParticle quad)) continue;
			AuraDot dot = dot(quad, partial);
			if (dot != null) dots.add(dot);
		}
		return dots;
	}

	private AuraDot dot(SingleQuadParticle quad, float partial) {
		ParticleAccessor place = (ParticleAccessor) quad;
		SingleQuadParticleAccessor look = (SingleQuadParticleAccessor) quad;
		int opacity = channel(look.dyeluxe$alpha());
		if (opacity == 0 || look.dyeluxe$sprite() == null) return null;
		double positionX = Mth.lerp(partial, place.dyeluxe$oldX(), place.dyeluxe$x()) - origin.x;
		double positionY = Mth.lerp(partial, place.dyeluxe$oldY(), place.dyeluxe$y()) - origin.y;
		double positionZ = Mth.lerp(partial, place.dyeluxe$oldZ(), place.dyeluxe$z()) - origin.z;
		int colour = ARGB.color(opacity, channel(look.dyeluxe$red()), channel(look.dyeluxe$green()), channel(look.dyeluxe$blue()));
		return new AuraDot(positionX, positionY, positionZ, quad.getQuadSize(partial), look.dyeluxe$sprite(), colour);
	}

	private static int channel(float value) {
		return Math.round(Math.max(0, Math.min(1, value)) * FULL);
	}

	@Override
	public Entity wearer() {
		return Minecraft.getInstance().player;
	}

	@Override
	public Vec3 centre(Entity wearer) {
		return origin;
	}

	@Override
	public Particle create(ParticleOptions type, Vec3 at) {
		ParticleEngineInvoker engine = (ParticleEngineInvoker) Minecraft.getInstance().particleEngine;
		Particle particle = engine.dyeluxe$make(type, at.x, at.y, at.z, 0, 0, 0);
		if (particle != null) add(particle);
		return particle;
	}

	@Override
	public void add(Particle particle) {
		particles.add(particle);
	}
}
