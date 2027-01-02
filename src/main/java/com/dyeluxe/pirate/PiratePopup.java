package com.dyeluxe.pirate;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.pirate.shape.PopupShape;
import com.dyeluxe.pirate.subject.PopupSubject;
import com.dyeluxe.pirate.subject.WonItems;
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
		PopupShape.init();
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Dyeluxe.id("pirate_popup"), PiratePopup::render);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> show = null));
		ClientTickEvents.END_CLIENT_TICK.register(PiratePopup::tick);
	}

	public static void play(String dyeName, int dyeColour, PopMode result, boolean lootshared, DyeExtras extras) {
		WonItems dye = WonItems.one(PopupSubject.dye(dyeName, dyeColour), result);
		show = new PopupShow(dye, lootshared, extras);
		DyeHeads.whenReady(dyeName, () -> {
			PopupShow current = show;
			if (current == null || !current.isFor(dyeName)) return;
			current.start();
		});
	}

	public static void play(WonItems items, PopupExtras extras) {
		PopupShow started = new PopupShow(items, false, extras);
		started.start();
		show = started;
	}

	public static boolean changeResultLate(String id, boolean doubled) {
		PopupShow current = show;
		return current != null && current.changeResultLate(id, doubled ? PopMode.DOUBLED : PopMode.DELETED);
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
		return current != null ? current.jolt(fieldOfView) : null;
	}

	private static void tick(Minecraft client) {
		PopupShow current = show;
		if (current != null) current.tick(client);
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		PopupShow current = show;
		if (current != null) current.draw(graphics);
	}
}
