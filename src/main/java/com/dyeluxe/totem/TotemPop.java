package com.dyeluxe.totem;

import com.dyeluxe.Dyeluxe;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class TotemPop {
	public static final float NAME_IN = 0.18f;
	public static final float NAME_OUT = 0.84f;

	private static final GlassShatter GLASS = new GlassShatter();
	private static final ItemCrumble CRUMBLE = new ItemCrumble();
	private static final LootshareSparkle SPARKLE = new LootshareSparkle();
	private static final PopScreenshot SCREENSHOT = new PopScreenshot();

	private static PopMode next = PopMode.NONE;
	private static PopMode mode = PopMode.NONE;
	private static String dye;
	private static String dyeWaitingForResult;
	private static ItemRow row = ItemRow.EMPTY;
	private static float itemHeight;

	private TotemPop() {}

	public static void init() {
		addToHud("totem_shatter", GLASS::draw);
		addToHud("slayer_break", CRUMBLE::draw);
		addToHud("totem_lootshare", SPARKLE::draw);
		ClientTickEvents.END_CLIENT_TICK.register(SCREENSHOT::tick);
	}

	private static void addToHud(String id, HudElement element) {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Dyeluxe.id(id), element);
	}

	public static void play(Minecraft client, ItemStack stack, String dyeName, PopMode popMode, boolean lootshared) {
		next = popMode;
		SPARKLE.prepare(lootshared);
		client.player.displayItemActivation(stack);
		dye = dyeName;
		dyeWaitingForResult = mode == PopMode.NONE ? dyeName : null;
	}

	public static void takeScreenshotSoon() {
		SCREENSHOT.takeSoon(dye);
	}

	public static boolean onScreen() {
		Minecraft client = Minecraft.getInstance();
		return client.player != null && client.player.itemActivation().isActive() || GLASS.isFalling();
	}

	public static void playSmall(Minecraft client, List<SmallItem> items) {
		changeSmall(items);
		next = PopMode.SMALL;
		client.player.displayItemActivation(items.get(0).stack());
		itemHeight = PopHeight.of(client, items, client.player.itemActivation().offY());
	}

	public static void changeSmall(List<SmallItem> items) {
		row = new ItemRow(items);
	}

	public static void onActivation() {
		mode = next;
		next = PopMode.NONE;
		dyeWaitingForResult = null;
		SPARKLE.popStarts();
		GLASS.reset();
		CRUMBLE.reset();
		SCREENSHOT.reset();
	}

	public static boolean changeResultLate(String dyeName, boolean doubled) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || mode != PopMode.NONE) return false;
		if (!dyeName.equals(dyeWaitingForResult) || !beforePeak(client)) return false;
		dyeWaitingForResult = null;
		mode = doubled ? PopMode.DOUBLED : PopMode.DELETED;
		return true;
	}

	public static boolean smallCanChange() {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.player == null) return false;
		return mode == PopMode.SMALL && beforePeak(client);
	}

	private static boolean beforePeak(Minecraft client) {
		var activation = client.player.itemActivation();
		return activation.isActive() && TotemCurve.beforePeak(activation.ticks());
	}

	static void shatter(float offsetX, float offsetY) {
		GLASS.start(dye, offsetX, offsetY);
	}

	static void breakItems(float offsetX, float offsetY) {
		CRUMBLE.start(row, offsetX, offsetY);
	}

	public static PopMode mode() {
		return mode;
	}

	public static ItemRow row() {
		return row;
	}

	public static float itemHeight() {
		return itemHeight;
	}
}
