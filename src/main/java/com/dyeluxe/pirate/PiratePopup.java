package com.dyeluxe.pirate;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.pirate.texture.PictureLoader;
import com.dyeluxe.totem.PopMode;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class PiratePopup {
	private static volatile PopupShow show;

	private PiratePopup() {}

	public static void init() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Dyeluxe.id("pirate_popup"), PiratePopup::render);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (Settings.animation() == Settings.Animation.PIRATE) preload();
		}));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> show = null));
		ClientTickEvents.END_CLIENT_TICK.register(PiratePopup::tick);
	}

	public static void preload() {
		PictureLoader.load(PiratePopup::startIfReady);
	}

	public static void play(String dyeName, int dyeColour, boolean aura, PopMode result, boolean lootshared) {
		show = new PopupShow(dyeName, dyeColour, aura, result, lootshared);
		preload();
		DyeHeads.whenReady(dyeName, () -> {
			PopupShow current = show;
			if (current == null || !current.isFor(dyeName)) return;
			current.headIsReady();
			startIfReady();
		});
	}

	private static void startIfReady() {
		PopupShow current = show;
		if (current != null) current.startIfReady(PictureLoader.pictures());
	}

	public static boolean changeResultLate(String dyeName, boolean doubled) {
		PopupShow current = show;
		return current != null && current.isFor(dyeName) && current.changeResultLate(doubled ? PopMode.DOUBLED : PopMode.DELETED);
	}

	public static boolean busy() {
		PopupShow current = show;
		return current != null && current.isBusy();
	}

	static boolean revealedSince(long time) {
		PopupShow current = show;
		return current != null && current.revealedSince(time);
	}

	public static CameraJolt.Turn jolt(float fieldOfView) {
		PopupShow current = show;
		return current != null && current.isPlaying() ? CameraJolt.turn(current.seconds(), fieldOfView) : null;
	}

	private static void tick(Minecraft client) {
		PopupShow current = show;
		if (current != null) current.tick(client);
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		PopupShow current = show;
		if (current != null) current.draw(graphics, PictureLoader.pictures());
	}
}
