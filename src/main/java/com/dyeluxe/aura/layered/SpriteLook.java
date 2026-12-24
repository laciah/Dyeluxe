package com.dyeluxe.aura.layered;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.aura.engine.AuraRandom;
import com.dyeluxe.aura.engine.ParticleMaker;
import com.dyeluxe.aura.engine.ParticleSprites;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

public final class SpriteLook implements ParticleLook {
	private static final String MINECRAFT = "minecraft";
	private static final boolean GLOWS = true;
	private static final boolean DARK_AT_NIGHT = false;
	private static final TextureAtlasSprite[] NONE = {};

	private static final int PUFF_PICTURES = 8;
	private static final int EXPLOSION_PICTURES = 16;
	private static final int DETECTION_PICTURES = 5;
	private static final int SPLASH_PICTURES = 4;
	private static final int GOLD_HEART_PICTURES = 3;
	private static final int BINGO_NUMBERS = 10;
	private static final int LEAF_PICTURES = 12;
	private static final int CHERRY_PICTURES = 12;
	private static final int LETTERS = 26;

	public static final SpriteLook GENERIC = backwards("generic", PUFF_PICTURES, DARK_AT_NIGHT);
	public static final SpriteLook GLITTER = backwards("glitter", PUFF_PICTURES, GLOWS);
	public static final SpriteLook SPARK = backwards("spark", PUFF_PICTURES, GLOWS);
	public static final SpriteLook SPELL = backwards("spell", PUFF_PICTURES, DARK_AT_NIGHT);
	public static final SpriteLook EFFECT = backwards("effect", PUFF_PICTURES, DARK_AT_NIGHT);

	public static final SpriteLook EXPLOSION = forwards("explosion", EXPLOSION_PICTURES, GLOWS);
	public static final SpriteLook DETECTION = forwards("trial_spawner_detection", DETECTION_PICTURES, GLOWS);
	public static final SpriteLook SPLASH = forwards("splash", SPLASH_PICTURES, DARK_AT_NIGHT);
	public static final SpriteLook GOLD_HEART = forwards("goldheart", GOLD_HEART_PICTURES, GLOWS);

	public static final SpriteLook BINGO_NUMBER = anyOf(Dyeluxe.ID, BINGO_NUMBERS, DARK_AT_NIGHT, number -> "num_" + (number + 1));
	public static final SpriteLook SEVEN = new SpriteLook(Dyeluxe.ID, 1, false, DARK_AT_NIGHT, number -> "num_7");
	public static final SpriteLook LEAF = anyOf(Dyeluxe.ID, LEAF_PICTURES, DARK_AT_NIGHT, number -> "leaf_bright_" + number);
	public static final SpriteLook CHERRY = anyOf(MINECRAFT, CHERRY_PICTURES, DARK_AT_NIGHT, number -> "cherry_" + number);
	public static final SpriteLook GALACTIC = anyOf(MINECRAFT, LETTERS, GLOWS, number -> "sga_" + (char) ('a' + number));

	public static final SpriteLook GLINT = still("glint", DARK_AT_NIGHT);
	public static final SpriteLook GLOW = still("glow", GLOWS);
	public static final SpriteLook COPPER_FIRE = still("copper_fire_flame", GLOWS);
	public static final SpriteLook FIRE = still("flame", GLOWS);
	public static final SpriteLook LAVA = still("lava", GLOWS);
	public static final SpriteLook VAULT = still("vault_connection", GLOWS);
	public static final SpriteLook ENCHANTED_HIT = still("enchanted_hit", DARK_AT_NIGHT);
	public static final SpriteLook CRITICAL_HIT = still("critical_hit", DARK_AT_NIGHT);
	public static final SpriteLook OMINOUS = still("ominous_spawning", GLOWS);
	public static final SpriteLook DRIP_FALL = still("drip_fall", DARK_AT_NIGHT);
	public static final SpriteLook DRIP_LAND = still("drip_land", DARK_AT_NIGHT);
	public static final SpriteLook FLASH = still("flash", GLOWS);

	private final boolean glows;
	private final boolean picksOne;
	private final List<Identifier> pictures;
	private TextureAtlasSprite[] frames = NONE;

	private SpriteLook(String namespace, int count, boolean picksOne, boolean glows, IntFunction<String> name) {
		this.picksOne = picksOne;
		this.glows = glows;
		pictures = IntStream.range(0, count)
				.mapToObj(number -> Identifier.fromNamespaceAndPath(namespace, name.apply(number)))
				.toList();
	}

	private static SpriteLook forwards(String name, int count, boolean glows) {
		return new SpriteLook(MINECRAFT, count, false, glows, number -> name + "_" + number);
	}

	private static SpriteLook backwards(String name, int count, boolean glows) {
		return new SpriteLook(MINECRAFT, count, false, glows, number -> name + "_" + (count - 1 - number));
	}

	private static SpriteLook anyOf(String namespace, int count, boolean glows, IntFunction<String> name) {
		return new SpriteLook(namespace, count, true, glows, name);
	}

	private static SpriteLook still(String name, boolean glows) {
		return new SpriteLook(MINECRAFT, 1, false, glows, number -> name);
	}

	@Override
	public void load(ParticleMaker particles, Vec3 position) {
		frames = findSprites();
	}

	@Override
	public Particle make(ParticleMaker particles, Vec3 position, double size, int life, int colour) {
		return particles.ofFrames(nextFrames(), glows, position, size, life, colour);
	}

	private TextureAtlasSprite[] nextFrames() {
		if (!picksOne || frames.length == 0) return frames;
		TextureAtlasSprite picked = frames[AuraRandom.below(frames.length)];
		return new TextureAtlasSprite[] {picked};
	}

	private TextureAtlasSprite[] findSprites() {
		try {
			ParticleSprites sprites = new ParticleSprites();
			return pictures.stream().map(sprites::find).filter(Objects::nonNull).toArray(TextureAtlasSprite[]::new);
		} catch (RuntimeException error) {
			return NONE;
		}
	}
}
