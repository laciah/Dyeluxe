package com.dyeluxe.totem;

import net.minecraft.world.item.ItemStack;

public record SmallItem(ItemStack stack, PopMode mode) {
	boolean doubled() {
		return mode == PopMode.DOUBLED;
	}

	boolean deleted() {
		return mode == PopMode.DELETED;
	}
}
