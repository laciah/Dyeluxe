package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.InventoryHead;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.render.SkullTexture;
import com.dyeluxe.slayer.SlayerDrop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

final class DropIcon {
	static final int SIZE = 16;

	private final ResolvableProfile face;
	private final Identifier packHead;
	private final TextureAtlasSprite sprite;

	DropIcon(SlayerDrop drop) {
		ItemStack stack = drop.stack();
		face = stack.get(DataComponents.PROFILE);
		packHead = face == null ? SkullTexture.of(stack) : null;
		sprite = isHead() ? null : spriteOf(stack);
	}

	private boolean isHead() {
		return face != null || packHead != null;
	}

	private static TextureAtlasSprite spriteOf(ItemStack stack) {
		Minecraft client = Minecraft.getInstance();
		ItemStackRenderState look = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(look, stack, ItemDisplayContext.GUI, client.level, null, 0);
		Material.Baked material = look.pickParticleMaterial(RandomSource.create());
		return material == null ? null : material.sprite();
	}

	private Identifier headPicture() {
		if (packHead != null) return packHead;
		PlayerSkin loaded = SkullTexture.whenLoaded(face);
		return loaded == null ? null : loaded.body().texturePath();
	}

	void draw(Painter draw, int left, int top) {
		int size = draw.pixels(SIZE);
		if (isHead()) {
			Identifier picture = headPicture();
			if (picture != null) InventoryHead.draw(draw, picture, left, top, size);
		} else if (sprite != null) {
			draw.graphics().blitSprite(RenderPipelines.GUI_TEXTURED, sprite, left, top, size, size, draw.faded(Palette.WHITE));
		}
	}
}
