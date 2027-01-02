package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dungeon.loot.ChestKind;
import com.dyeluxe.dungeon.loot.ChestRun;
import com.dyeluxe.dungeon.loot.Drop;
import com.dyeluxe.dungeon.loot.Floor;
import com.dyeluxe.dungeon.loot.KuudraTier;
import com.dyeluxe.dungeon.roll.CaseScreen;
import com.dyeluxe.dungeon.sound.RollSound;
import com.dyeluxe.hypixel.Hypixel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.ChestMenu;

public final class CaseOpening {
	private static ContainerScreen opened;

	private CaseOpening() {}

	public static void init() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(CaseOpening::getReady));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(CaseOpening::forget));
	}

	public static void getReady() {
		if (!Settings.caseOpening() && !Settings.kuudraCaseOpening()) return;
		Floor.init();
		KuudraTier.init();
		Drop.warmHeads();
		RollSound.mixTick();
	}

	private static boolean on(ChestKind kind) {
		return Hypixel.featuresOn() && (kind.isKuudra() ? Settings.kuudraCaseOpening() : Settings.caseOpening());
	}

	static boolean onInCroesus(ChestKind kind) {
		return on(kind) && (kind.isKuudra() ? Settings.kuudraCaseInVesuvius() : Settings.caseInCroesus());
	}

	public static Screen instead(Screen screen) {
		if (!(screen instanceof ContainerScreen chest) || chest == opened) return screen;
		String title = ChatText.plain(chest.getTitle());
		CroesusRun.onMenuOpened(title);
		ChestKind kind = ChestKind.named(title);
		if (kind == null || !on(kind) || !new ChestContents(chest.getMenu()).fits()) return screen;
		String place = SidebarRun.shortName();
		boolean canRoll = place == null ? onInCroesus(kind) : ChestRun.withShortName(place) != null;
		if (!canRoll) return screen;
		return new CaseScreen(chest, kind);
	}

	public static void show(ContainerScreen chest) {
		ChestMenu menu = chest.getMenu();
		opened = chest;
		Minecraft.getInstance().gui.setScreen(chest);
		menu.initializeContents(menu.getStateId(), menu.getItems(), menu.getCarried());
	}

	public static void onItemsChanged() {
		if (Minecraft.getInstance().gui.screen() instanceof CaseScreen rolling) rolling.onItemsChanged();
	}

	public static boolean chestCoversScreen(Minecraft client) {
		Screen screen = client.gui.screen();
		return screen instanceof AbstractContainerScreen<?> || screen instanceof CaseScreen;
	}

	private static void forget() {
		opened = null;
		CroesusRun.forget();
	}
}
