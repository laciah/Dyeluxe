package com.dyeluxe.aura.engine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

public final class ParticleSprites {
	private final TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);

	public TextureAtlasSprite find(Identifier id) {
		TextureAtlasSprite sprite = atlas.getSprite(id);
		return sprite == atlas.missingSprite() ? null : sprite;
	}
}
