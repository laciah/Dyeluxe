package com.dyeluxe.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ParticleEngine.class)
public interface ParticleEngineInvoker {
	@Invoker("makeParticle")
	<Kind extends ParticleOptions> Particle dyeluxe$make(Kind type, double positionX, double positionY, double positionZ, double speedX, double speedY, double speedZ);
}
