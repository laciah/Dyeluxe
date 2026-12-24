package com.dyeluxe.aura.engine;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

final class SpriteParticle extends SingleQuadParticle {
	private static final TextureAtlasSprite[] STILL = {};

	private final TextureAtlasSprite[] frames;
	private final boolean bright;

	SpriteParticle(ClientLevel level, Vec3 at, TextureAtlasSprite sprite) {
		this(level, at, sprite, STILL, false);
	}

	SpriteParticle(ClientLevel level, Vec3 at, TextureAtlasSprite[] frames, boolean bright) {
		this(level, at, frames[0], frames, bright);
	}

	private SpriteParticle(ClientLevel level, Vec3 at, TextureAtlasSprite first, TextureAtlasSprite[] frames, boolean bright) {
		super(level, at.x, at.y, at.z, first);
		this.frames = frames;
		this.bright = bright;
		this.gravity = 0;
		this.hasPhysics = false;
	}

	void showFrame(int age, int life) {
		if (frames.length > 1) setSprite(frames[Math.min(frames.length - 1, age * frames.length / Math.max(1, life))]);
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	protected int getLightCoords(float partial) {
		return bright ? LightCoordsUtil.FULL_BRIGHT : super.getLightCoords(partial);
	}
}
