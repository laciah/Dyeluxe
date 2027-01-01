package com.dyeluxe.slayer;

import com.dyeluxe.chat.ChatText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;

final class BossTag {
	private static final String OLD_START = "Spawned by: ";
	private static final String ENDING = " SLAYER BOSS";

	private BossTag() {}

	static boolean isMine(Entity entity) {
		if (!(entity instanceof ArmorStand)) return false;
		Component name = entity.getCustomName();
		LocalPlayer player = Minecraft.getInstance().player;
		return name != null && player != null && names(ChatText.plain(name), player.getGameProfile().name());
	}

	static boolean names(String tag, String player) {
		String shown = tag.strip();
		return shown.equals(player + "'s" + ENDING) || shown.equals(player + "'" + ENDING) || shown.equals(OLD_START + player);
	}
}
