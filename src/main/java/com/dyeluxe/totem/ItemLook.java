package com.dyeluxe.totem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

final class ItemLook {
	private static final float HEAD_SIZE = 0.75f;
	private static final float ITEM_SIZE = 0.9f;
	private static final float WIDEST_FULL_SIZE = 0.68f;

	private ItemLook() {}

	static ItemStackRenderState of(Minecraft client, ItemStack stack) {
		ItemStackRenderState look = new ItemStackRenderState();
		load(client, look, stack);
		return look;
	}

	static void load(Minecraft client, ItemStackRenderState look, ItemStack stack) {
		client.getItemModelResolver().updateForTopItem(look, stack, ItemDisplayContext.FIXED, client.level, null, 0);
	}

	static float size(ItemStackRenderState look, ItemStack stack) {
		AABB box = look.getModelBoundingBox();
		float usualSize = stack.is(Items.PLAYER_HEAD) ? HEAD_SIZE : ITEM_SIZE;
		return usualSize * shrinkToFit(Math.max(box.getXsize(), box.getYsize()));
	}

	static float shrinkToFit(double widest) {
		return widest <= WIDEST_FULL_SIZE ? 1 : (float) (WIDEST_FULL_SIZE / widest);
	}
}
