package com.dyeluxe.dye;

import com.dyeluxe.render.HeadItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class DyeLooks {
	private static final String ENDING = " Dye";
	private static final int WHITE = 0xFFFFFF;

	private DyeLooks() {}

	public static void init() {
		ClientLifecycleEvents.CLIENT_STARTED.register(DyeLooks::warm);
		ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> client.execute(() -> warm(client)));
	}

	public static String shortName(String dyeName) {
		return dyeName.endsWith(ENDING) ? dyeName.substring(0, dyeName.length() - ENDING.length()) : dyeName;
	}

	public static int hexOf(String dyeName) {
		return hexOf(dyeName, WHITE);
	}

	public static int hexOf(String dyeName, int fallback) {
		Dye dye = Dyes.named(dyeName);
		return dye == null ? fallback : dye.hex();
	}

	public static ChatFormatting nameColour(String dyeName) {
		Dye dye = Dyes.named(dyeName);
		return dye == null ? ChatFormatting.WHITE : dye.nameColour();
	}

	public static ItemStack stack(String dyeName) {
		String skin = skin(dyeName);
		return skin == null ? new ItemStack(Items.DYE.white()) : HeadItem.of(dyeName, skin);
	}

	public static String skin(String dyeName) {
		Dye dye = Dyes.named(dyeName);
		return dye == null ? null : dye.skin();
	}

	private static void warm(Minecraft client) {
		for (String dye : Dyes.shown()) {
			DyeHeads.skin(dye, false);
			DyeHeads.skin(dye, true);
			client.getSkinManager().get(HeadItem.profile(dye, skin(dye)));
		}
	}
}
