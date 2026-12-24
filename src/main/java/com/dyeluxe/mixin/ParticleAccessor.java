package com.dyeluxe.mixin;

import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.particle.Particle;

@Mixin(Particle.class)
public interface ParticleAccessor {
	@Accessor("x")
	double dyeluxe$x();

	@Accessor("y")
	double dyeluxe$y();

	@Accessor("z")
	double dyeluxe$z();

	@Accessor("xo")
	double dyeluxe$oldX();

	@Accessor("yo")
	double dyeluxe$oldY();

	@Accessor("zo")
	double dyeluxe$oldZ();
}
