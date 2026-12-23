package com.dyeluxe;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

final class DyeluxeCommand {
	private DyeluxeCommand() {}

	static void init() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
			var node = dispatcher.register(ClientCommands.literal("dyeluxe")
					.executes(ctx -> {
						DyeluxeScreen.openNextTick();
						return 1;
					})
					.then(ClientCommands.literal("resetrepo").executes(ctx -> resetRepo(ctx.getSource()))));
			dispatcher.register(ClientCommands.literal("dl").executes(node.getCommand()).redirect(node));
		});
	}

	private static int resetRepo(FabricClientCommandSource source) {
		if (NeuRepo.isLoading()) {
			source.sendFeedback(DyeluxeText.prefix().append(Component.literal("Already refreshing, wait a moment")));
			return 0;
		}
		source.sendFeedback(DyeluxeText.prefix().append(Component.literal("Refreshing NEU repo")));
		Minecraft client = source.getClient();
		NeuRepo.load(true).whenComplete((ignored, error) -> client.execute(() -> {
			if (client.player != null) DyeluxeText.send(repoStatus());
		}));
		return 1;
	}

	static Component repoStatus() {
		return NeuRepo.state() == NeuRepo.State.LOADED
				? DyeluxeText.prefix().append(Component.literal("NEU repo loaded"))
				: DyeluxeText.prefix().append(Component.literal("NEU repo failed to load").withStyle(ChatFormatting.RED));
	}
}
