package com.dyeluxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

@Mixin(SingleQuadParticle.class)
public interface SingleQuadParticleAccessor {
	@Accessor("sprite")
	TextureAtlasSprite dyeluxe$sprite();

	@Accessor("rCol")
	float dyeluxe$red();

	@Accessor("gCol")
	float dyeluxe$green();

	@Accessor("bCol")
	float dyeluxe$blue();

	@Accessor("alpha")
	float dyeluxe$alpha();

	@Accessor("alpha")
	void dyeluxe$setAlpha(float alpha);

	@Accessor("quadSize")
	void dyeluxe$setQuadSize(float size);
}
