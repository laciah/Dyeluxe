package com.dyeluxe.command;

import com.dyeluxe.gui.DyeluxeScreen;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

public final class DyeluxeCommand {
	private DyeluxeCommand() {}

	public static void init() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
			var dyeluxe = dispatcher.register(ClientCommands.literal("dyeluxe").executes(command -> openMenu()));
			dispatcher.register(ClientCommands.literal("dl").executes(dyeluxe.getCommand()).redirect(dyeluxe));
		});
	}

	private static int openMenu() {
		DyeluxeScreen.openNextTick();
		return 1;
	}
}
