package com.dyeluxe.slayer;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.Settings;
import com.dyeluxe.pirate.HeldDropLines;
import com.dyeluxe.rare.DropPlayer;
import com.dyeluxe.rare.HelmetResult;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class SlayerDrops {
	private static final DropPlayer PLAYER = new DropPlayer("slayer_drop",
			Settings::slayerAnimation, Settings::slayerNames, client -> false);

	private SlayerDrops() {}

	public static void init() {
		PLAYER.init();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (Settings.slayersAnimated()) warmHeads();
		}));
	}

	public static void warmHeads() {
		var skins = Minecraft.getInstance().getSkinManager();
		for (SlayerDrop drop : SlayerDrop.values()) drop.warmHead(skins);
	}

	public static boolean showInChat(Component message) {
		if (!Settings.slayersAnimated() || Minecraft.getInstance().player == null) return true;
		try {
			SlayerLine line = new SlayerLine(message);
			boolean isDrop = animated(line.drop());
			boolean isHelmetResult = animated(line.helmetDrop());
			if (!isDrop && !isHelmetResult) return true;
			long arrivedAt = System.nanoTime();
			if (isHelmetResult && Settings.slayerHelmet()) playHelmetResult(line);
			if (isDrop) play(line);
			if (!hidesMessage()) return true;
			HeldDropLines.hold(message, isDrop, arrivedAt);
			return false;
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play slayer drop animation", error);
			return true;
		}
	}

	public static boolean hidesMessage() {
		return Settings.slayersUsePirateToken() && Settings.slayerHideMessage();
	}

	private static boolean animated(SlayerDrop drop) {
		return drop != null && drop.animated();
	}

	public static void play(SlayerLine line) {
		SlayerDrop drop = line.drop();
		if (drop != null) PLAYER.play(drop, line.title());
	}

	public static void playHelmetResult(SlayerLine line) {
		HelmetResult result = line.helmetResult();
		if (result != null) PLAYER.applyResult(result);
	}
}
