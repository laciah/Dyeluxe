package com.dyeluxe.gui.draw;

import com.dyeluxe.render.BigItem3D;
import com.dyeluxe.render.HeadAngle;
import com.dyeluxe.render.SkullTexture;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

public final class ItemIcon {
	private static final int TEXTURE_PIXELS = 16;
	private static final float DRAWING_ROOM = 1.5f;
	private static final double BLOCK_AS_WIDE_AS_HEAD = 0.86;

	private final ItemStack stack;
	private final ResolvableProfile face;
	private final RandomSource random = RandomSource.create();
	private SpriteContents measured;
	private SpriteMiddle middle = SpriteMiddle.CENTRED;

	public ItemIcon(ItemStack stack) {
		this.stack = stack;
		face = stack.get(DataComponents.PROFILE);
	}

	public void draw(Painter draw, int left, int top, int slotSize, int tint) {
		boolean stillLoading = face != null && SkullTexture.whenLoaded(face) == null;
		if (stillLoading) return;
		TrackingItemStackRenderState look = BigItem3D.look(stack);
		boolean flat = face == null && !look.usesBlockLight();
		int size = flat ? sharpSize(slotSize) : solidSize(slotSize);
		if (flat) measure(look);
		float centreX = left + slotSize / 2f + Math.round((0.5 - middle.across()) * size);
		float centreY = top + slotSize / 2f + Math.round((0.5 - middle.down()) * size);
		var pose = draw.graphics().pose();
		pose.pushMatrix();
		pose.translate(centreX, centreY);
		BigItem3D.draw(draw.graphics(), look, size, slotSize * DRAWING_ROOM,
				HeadAngle.NOT_TURNED, draw.fade(), tint, draw.clipped());
		pose.popMatrix();
	}

	private int solidSize(int slotSize) {
		boolean block = face == null && stack.getItem() instanceof BlockItem;
		return block ? (int) Math.round(slotSize * BLOCK_AS_WIDE_AS_HEAD) : slotSize;
	}

	private void measure(TrackingItemStackRenderState look) {
		var material = look.pickParticleMaterial(random);
		if (material == null || material.sprite().contents() == measured) return;
		measured = material.sprite().contents();
		middle = SpriteMiddle.of(measured);
	}

	private static int sharpSize(int slotSize) {
		int times = (int) Math.ceil(slotSize / (double) TEXTURE_PIXELS - 0.5);
		return times == 0 ? slotSize : times * TEXTURE_PIXELS;
	}
}
