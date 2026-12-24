package com.dyeluxe.aura.layered;

import com.dyeluxe.aura.engine.ParticleMaker;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;

public interface ParticleLook {
	void load(ParticleMaker particles, Vec3 position);

	Particle make(ParticleMaker particles, Vec3 position, double size, int life, int colour);
}
