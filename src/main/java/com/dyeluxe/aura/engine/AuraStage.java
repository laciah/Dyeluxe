package com.dyeluxe.aura.engine;

import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface AuraStage {
	Entity wearer();

	Vec3 centre(Entity wearer);

	Particle create(ParticleOptions type, Vec3 at);

	void add(Particle particle);
}
