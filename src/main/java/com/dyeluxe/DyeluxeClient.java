package com.dyeluxe;

import net.fabricmc.api.ClientModInitializer;

public class DyeluxeClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		moveOldConfig();
		DyeluxeSettings.load();
		DyeCollection.load();
		DyeSources.load();
		NeuRepo.load(false);
		Hypixel.init();
		PlayerRank.init();
		DyePurchase.init();
		DyeJingle.init();
		DyeluxeCommand.init();
		PiratePopup.init();
		TotemDice.init();
		SlayerDrops.init();
		HeadPip.init();
		ModelPip.init();
		DyeluxeScreen.register();
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (NeuRepo.state() == NeuRepo.State.FAILED && !NeuRepo.isLoading()) NeuRepo.load(false);
		});
	}

	private static void moveOldConfig() {
		java.nio.file.Path dir = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
		java.nio.file.Path old = dir.resolve("dyes"), now = dir.resolve("dyeluxe");
		if (!java.nio.file.Files.isDirectory(old) || java.nio.file.Files.exists(now)) return;
		try {
			java.nio.file.Files.move(old, now);
			org.slf4j.LoggerFactory.getLogger("Dyeluxe").info("[Dyeluxe] Moved config/dyes to config/dyeluxe");
		} catch (java.io.IOException e) {
			org.slf4j.LoggerFactory.getLogger("Dyeluxe").warn("[Dyeluxe] Could not move config/dyes to config/dyeluxe", e);
		}
	}
}
