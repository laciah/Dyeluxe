package com.dyeluxe.drop;

import com.dyeluxe.pirate.PiratePopup;
import com.dyeluxe.totem.PopMode;
import com.dyeluxe.totem.TotemPop;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class DropPreview {
	private static Screen menuToReopen;

	private DropPreview() {}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(DropPreview::tick);
	}

	public static void play(String dye, PopMode result) {
		Minecraft client = Minecraft.getInstance();
		Screen menu = client.gui.screen();
		client.gui.setScreen(null);
		DyeDrops.preview(dye, result);
		DyeJingle.play();
		menuToReopen = menu;
	}

	private static void tick(Minecraft client) {
		if (menuToReopen == null) return;
		boolean doingSomethingElse = client.player == null || client.gui.screen() != null;
		if (doingSomethingElse) {
			menuToReopen = null;
			return;
		}
		if (TotemPop.onScreen() || PiratePopup.busy()) return;
		Screen menu = menuToReopen;
		menuToReopen = null;
		client.gui.setScreen(menu);
	}
}
