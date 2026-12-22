package com.dyeluxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;

@Mixin(ParticleEngine.class)
public interface ParticleEngineInvoker {
	@Invoker("makeParticle")
	<T extends ParticleOptions> Particle dyeluxe$make(T type, double x, double y, double z, double vx, double vy, double vz);
}
