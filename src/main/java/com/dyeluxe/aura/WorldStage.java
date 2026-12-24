package com.dyeluxe.aura;

import com.dyeluxe.aura.engine.AuraStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

final class WorldStage implements AuraStage {
	private Entity other;

	void moveTo(Entity player) {
		other = player;
	}

	void moveToSelf() {
		other = null;
	}

	boolean isOnOther() {
		return other != null;
	}

	@Override
	public Entity wearer() {
		if (other == null) return Minecraft.getInstance().player;
		return other.isRemoved() ? null : other;
	}

	@Override
	public Vec3 centre(Entity wearer) {
		return wearer.position();
	}

	@Override
	public Particle create(ParticleOptions type, Vec3 at) {
		return Minecraft.getInstance().particleEngine.createParticle(type, at.x, at.y, at.z, 0, 0, 0);
	}

	@Override
	public void add(Particle particle) {
		Minecraft.getInstance().particleEngine.add(particle);
	}
}
