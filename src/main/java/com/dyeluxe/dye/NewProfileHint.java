package com.dyeluxe.dye;

import com.dyeluxe.chat.ChatNotice;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class NewProfileHint {
	private static boolean waiting;

	private NewProfileHint() {}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(NewProfileHint::tick);
	}

	static void profileChanged(boolean dyesRead) {
		waiting = !dyesRead;
	}

	static boolean isWaiting() {
		return waiting;
	}

	private static void tick(Minecraft client) {
		if (!waiting || client.player == null) return;
		waiting = false;
		ChatNotice.HINT.show("Do /dyes to load this profile's dyes!", "Then click the orange dye to open the dye list.");
	}
}
