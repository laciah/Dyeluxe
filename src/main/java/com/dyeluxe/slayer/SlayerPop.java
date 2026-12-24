package com.dyeluxe.slayer;

import com.dyeluxe.totem.PopMode;
import com.dyeluxe.totem.SmallItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.Future;

record SlayerPop(SlayerDrop drop, DropTitle title, ItemStack stack, Future<?> skin, PopMode mode) {
	private static final int RED = 0xFF5555;

	private static final DropTitle DELETED_TITLE = new DropTitle("You Deleted", RED);

	static boolean applyResult(List<SlayerPop> pops, SlayerHelmetResult result) {
		for (int index = 0; index < pops.size(); index++) {
			SlayerPop pop = pops.get(index);
			if (pop.drop != result.drop() || pop.mode != PopMode.NONE) continue;
			pops.set(index, pop.with(result.mode()));
			return true;
		}
		return false;
	}

	SlayerPop with(PopMode newMode) {
		return new SlayerPop(drop, title, stack, skin, newMode);
	}

	boolean skinReady() {
		return skin == null || skin.isDone();
	}

	DropTitle shownTitle() {
		return mode == PopMode.DELETED ? DELETED_TITLE : title;
	}

	Component label() {
		var name = Component.literal(drop.label());
		return mode == PopMode.DOUBLED ? name.append(Component.literal(" x2").withStyle(ChatFormatting.GREEN)) : name;
	}

	SmallItem item() {
		return new SmallItem(stack, mode);
	}
}
