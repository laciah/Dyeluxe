package com.dyeluxe.slayer;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.Settings;
import com.dyeluxe.pirate.PiratePopup;
import com.dyeluxe.totem.PopMode;
import com.dyeluxe.totem.SmallItem;
import com.dyeluxe.totem.TotemPop;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.List;

public final class SlayerDrops {
	static final SlayerQueue QUEUE = new SlayerQueue();
	private static List<SlayerPop> showing = List.of();

	private SlayerDrops() {}

	public static void init() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Dyeluxe.id("slayer_drop"), new SlayerNames()::draw);
		ClientTickEvents.END_CLIENT_TICK.register(SlayerDrops::tick);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (Settings.slayerDrops()) warmHeads();
		}));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(QUEUE::clear));
	}

	public static void warmHeads() {
		var skins = Minecraft.getInstance().getSkinManager();
		for (SlayerDrop drop : SlayerDrop.values()) drop.warmHead(skins);
	}

	public static void onMessage(Component message) {
		if (!Settings.slayerDrops()) return;
		try {
			SlayerLine line = new SlayerLine(message);
			if (Settings.slayerHelmet() && animated(line.helmetResult())) playHelmetResult(line);
			if (animated(line.drop())) play(line);
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play slayer drop animation", error);
		}
	}

	private static boolean animated(SlayerHelmetResult result) {
		return result != null && animated(result.drop());
	}

	private static boolean animated(SlayerDrop drop) {
		return drop != null && drop.animated();
	}

	public static void play(SlayerLine line) {
		SlayerDrop drop = line.drop();
		if (drop == null) return;
		DropTitle title = line.title();
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			ItemStack stack = drop.stack();
			ResolvableProfile face = stack.get(DataComponents.PROFILE);
			var skin = face == null ? null : client.playerSkinRenderCache().lookup(face);
			QUEUE.add(new SlayerPop(drop, title, stack, skin, PopMode.NONE), System.nanoTime());
		});
	}

	public static void playHelmetResult(SlayerLine line) {
		SlayerHelmetResult result = line.helmetResult();
		if (result != null) Minecraft.getInstance().execute(() -> applyResult(result, System.nanoTime()));
	}

	static void applyResult(SlayerHelmetResult result, long now) {
		if (QUEUE.applyResult(result)) return;
		boolean changedPlayingAnimation = TotemPop.smallCanChange() && SlayerPop.applyResult(showing, result);
		if (changedPlayingAnimation) TotemPop.changeSmall(items());
		else QUEUE.keepForLater(result, now);
	}

	private static void tick(Minecraft client) {
		if (!QUEUE.tick()) return;
		if (client.player == null || client.player.itemActivation().isActive() || PiratePopup.busy()) return;
		if (!QUEUE.skinsReady()) return;
		showing = QUEUE.takeRow();
		try {
			TotemPop.playSmall(client, items());
		} catch (Exception error) {
			showing = List.of();
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play slayer drop animation", error);
		}
	}

	private static List<SmallItem> items() {
		return showing.stream().map(SlayerPop::item).toList();
	}

	static List<SlayerPop> showing() {
		return showing;
	}
}
