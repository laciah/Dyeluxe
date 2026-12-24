package com.dyeluxe.aura.layered;

import com.dyeluxe.aura.engine.ParticleMaker;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.world.phys.Vec3;

import java.util.function.IntFunction;

public final class GameLook implements ParticleLook {
	public static final GameLook CLOUD = whole(ParticleTypes.CLOUD);
	public static final GameLook CRIT = whole(ParticleTypes.CRIT);
	public static final GameLook DUST = new GameLook(colour -> new DustParticleOptions(colour, 1), false);
	public static final GameLook END_ROD = whole(ParticleTypes.END_ROD);
	public static final GameLook FIREWORK = whole(ParticleTypes.FIREWORK);
	public static final GameLook LETTER = whole(ParticleTypes.ENCHANT);
	public static final GameLook NOTE = whole(ParticleTypes.NOTE);
	public static final GameLook POTION = new GameLook(colour -> SpellParticleOption.create(ParticleTypes.EFFECT, colour, 1), false);
	public static final GameLook SPLASH = whole(ParticleTypes.SPLASH);
	public static final GameLook WATER_DROP = whole(ParticleTypes.FALLING_WATER);
	public static final GameLook WITCH = whole(ParticleTypes.WITCH);

	public static final GameLook STILL_BUBBLE = picture(ParticleTypes.BUBBLE);
	public static final GameLook STILL_DROP = picture(ParticleTypes.FALLING_WATER);
	public static final GameLook STILL_GLOW = picture(ParticleTypes.GLOW);
	public static final GameLook STILL_SPLASH = picture(ParticleTypes.SPLASH);

	private final IntFunction<ParticleOptions> typeForColour;
	private final boolean onlyPicture;
	private TextureAtlasSprite picture;

	private GameLook(IntFunction<ParticleOptions> typeForColour, boolean onlyPicture) {
		this.typeForColour = typeForColour;
		this.onlyPicture = onlyPicture;
	}

	private static GameLook whole(ParticleOptions type) {
		return new GameLook(colour -> type, false);
	}

	private static GameLook picture(ParticleOptions type) {
		return new GameLook(colour -> type, true);
	}

	@Override
	public void load(ParticleMaker particles, Vec3 position) {
		if (onlyPicture) picture = particles.spriteOf(typeForColour.apply(0), position);
	}

	@Override
	public Particle make(ParticleMaker particles, Vec3 position, double size, int life, int colour) {
		if (onlyPicture) return particles.ofSprite(picture, position, size, life, colour);
		return particles.ofType(typeForColour.apply(colour), position, size, life, colour);
	}
}
