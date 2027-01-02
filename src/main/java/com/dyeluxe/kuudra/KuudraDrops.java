package com.dyeluxe.kuudra;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dungeon.chest.CaseOpening;
import com.dyeluxe.rare.ChestFind;
import com.dyeluxe.rare.DropPlayer;
import com.dyeluxe.rare.HelmetResult;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class KuudraDrops {
	private static final KuudraChat CHAT = new KuudraChat();
	private static final DropPlayer PLAYER = new DropPlayer("kuudra_drop",
			Settings.KUUDRA::animation, Settings.KUUDRA::names, CaseOpening::chestCoversScreen);

	private KuudraDrops() {}

	public static void init() {
		PLAYER.init();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (Settings.KUUDRA.animated()) warmHeads();
		}));
	}

	public static void warmHeads() {
		var skins = Minecraft.getInstance().getSkinManager();
		for (KuudraDrop drop : KuudraDrop.values()) drop.warmHead(skins);
	}

	public static void onMessage(Component message) {
		if (!Settings.KUUDRA.animated()) return;
		try {
			if (Settings.KUUDRA.helmet()) playHelmetResult(message);
			play(message);
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play Kuudra drop animation", error);
		}
	}

	public static void play(Component message) {
		for (ChestFind<KuudraDrop> find : CHAT.read(message, System.nanoTime())) PLAYER.play(find.drop(), find.title());
	}

	public static void playHelmetResult(Component message) {
		HelmetResult result = KuudraChat.helmetResult(message);
		if (result != null) PLAYER.applyResult(result);
	}
}
