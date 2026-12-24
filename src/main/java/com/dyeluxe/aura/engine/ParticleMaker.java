package com.dyeluxe.aura.engine;

import com.dyeluxe.mixin.SingleQuadParticleAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

public final class ParticleMaker {
	private static final int EXTRA_LIFE = 2;
	private static final float FULL = 255;

	private final AuraStage stage;

	ParticleMaker(AuraStage stage) {
		this.stage = stage;
	}

	public Particle ofType(ParticleOptions type, Vec3 at, double size, int life, int colour) {
		Particle particle = stage.create(type, at);
		if (particle == null) return null;
		holdStill(particle, life);
		if (particle instanceof SingleQuadParticle quad) paint(quad, size, colour);
		if (particle instanceof SimpleAnimatedParticle animated) animated.setFadeColor(colour);
		return particle;
	}

	public Particle ofSprite(TextureAtlasSprite sprite, Vec3 at, double size, int life, int colour) {
		ClientLevel level = Minecraft.getInstance().level;
		if (sprite == null || level == null) return null;
		return show(new SpriteParticle(level, at, sprite), size, life, colour);
	}

	public Particle ofFrames(TextureAtlasSprite[] frames, boolean bright, Vec3 at, double size, int life, int colour) {
		ClientLevel level = Minecraft.getInstance().level;
		if (frames.length == 0 || level == null) return null;
		return show(new SpriteParticle(level, at, frames, bright), size, life, colour);
	}

	public TextureAtlasSprite spriteOf(ParticleOptions type, Vec3 at) {
		Particle particle = stage.create(type, at);
		if (particle == null) return null;
		particle.remove();
		return particle instanceof SingleQuadParticleAccessor quad ? quad.dyeluxe$sprite() : null;
	}

	private Particle show(SpriteParticle particle, double size, int life, int colour) {
		stage.add(particle);
		holdStill(particle, life);
		paint(particle, size, colour);
		return particle;
	}

	private static void holdStill(Particle particle, int life) {
		particle.setParticleSpeed(0, 0, 0);
		particle.setLifetime(life + EXTRA_LIFE);
	}

	private static void paint(SingleQuadParticle quad, double size, int colour) {
		((SingleQuadParticleAccessor) quad).dyeluxe$setQuadSize((float) size);
		quad.setColor(ARGB.red(colour) / FULL, ARGB.green(colour) / FULL, ARGB.blue(colour) / FULL);
	}
}
