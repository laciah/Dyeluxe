package com.dyeluxe.other;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.Settings;
import com.dyeluxe.pirate.HeldDropLines;
import com.dyeluxe.rare.DropPlayer;
import com.dyeluxe.rare.HelmetResult;
import com.dyeluxe.rare.RareDrop;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class OtherDrops {
	private static final DropPlayer PLAYER = new DropPlayer("other_drop",
			Settings::otherAnimation, Settings::otherNames, client -> false);

	private OtherDrops() {}

	public static void init() {
		PLAYER.init();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (Settings.othersAnimated()) warmHeads();
		}));
	}

	public static void warmHeads() {
		var skins = Minecraft.getInstance().getSkinManager();
		for (OtherDrop drop : OtherDrop.values()) drop.warmHead(skins);
	}

	public static boolean showInChat(Component message) {
		if (!Settings.othersAnimated() || Minecraft.getInstance().player == null) return true;
		try {
			OtherDropLine line = new OtherDropLine(message);
			HelmetResult result = line.helmetResult();
			if (!isAnimated(line.drop()) && !(result != null && isAnimated(result.drop()))) return true;
			long arrivedAt = System.nanoTime();
			if (result == null || Settings.otherHelmet()) play(line);
			if (!hidesMessage()) return true;
			HeldDropLines.hold(message, line.drop() != null, arrivedAt);
			return false;
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play rare drop animation", error);
			return true;
		}
	}

	private static boolean isAnimated(RareDrop drop) {
		return drop instanceof OtherDrop found && found.animated();
	}

	public static boolean hidesMessage() {
		return Settings.otherAnimation() == Settings.Animation.PIRATE && Settings.hideOtherMessage();
	}

	public static void play(OtherDropLine line) {
		if (line.helmetResult() != null) PLAYER.applyResult(line.helmetResult());
		if (line.drop() != null) PLAYER.play(line.drop(), line.title());
	}
}
