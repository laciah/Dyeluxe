package com.dyeluxe.pirate.texture;

import net.minecraft.resources.Identifier;

public record PictureTexture(Identifier id, int width, int height, float originX, float originY, float scaleX, float scaleY) {}
