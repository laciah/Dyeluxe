package com.dyeluxe.drop;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dye.DyeCollection;
import com.dyeluxe.hypixel.Hypixel;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DyePurchases {
	private static final Pattern SIRIUS_BID = Pattern.compile(
			"\\[NPC\\] Sirius: (?:\\[[^\\]]+\\] )?(?<name>\\w+) placed a bid of (?<coins>[\\d,]+) Coins!");
	private static final Pattern OWN_BID = Pattern.compile("You have placed a bid of (?<coins>[\\d,]+) Coins!");

	private static final Queue<Purchase> WAITING = new ConcurrentLinkedQueue<>();
	private static volatile String lastBid;

	private DyePurchases() {}

	public static void init() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay || !Hypixel.featuresOn()) return;
			String plain = ChatText.plain(message);
			if (ChatText.tooLong(plain) || ChatText.isOwn(plain)) return;
			onServerLine(plain);
		});
		ClientTickEvents.END_CLIENT_TICK.register(DyePurchases::showWaiting);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lastBid = null);
	}

	public static void onServerLine(String plain) {
		Purchase purchase = read(plain.lines().filter(line -> !line.isBlank()).findFirst().orElse("").strip());
		if (purchase != null) DyeCollection.ownDrop(purchase.dye());
	}

	static Purchase read(String line) {
		if (readBid(line)) return null;
		Purchase purchase = Purchase.read(line);
		if (purchase != null) WAITING.add(purchase);
		return purchase;
	}

	private static boolean readBid(String line) {
		Matcher announced = SIRIUS_BID.matcher(line);
		if (announced.matches()) {
			if (isYou(announced.group("name"))) lastBid = announced.group("coins");
			return true;
		}
		Matcher yourBid = OWN_BID.matcher(line);
		if (!yourBid.matches()) return false;
		lastBid = yourBid.group("coins");
		return true;
	}

	private static boolean isYou(String name) {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && name.equalsIgnoreCase(player.getName().getString());
	}

	private static void showWaiting(Minecraft client) {
		Purchase purchase;
		while ((purchase = WAITING.poll()) != null) show(client, purchase);
	}

	private static void show(Minecraft client, Purchase purchase) {
		String dye = purchase.dye();
		try {
			if (client.player == null) return;
			if (Settings.purchaseMessage()) {
				ChatText.sendQuiet(purchase.auctioned() ? auctionMessage(dye) : PurchaseText.fromShop(dye));
				DyeJingle.play();
			}
			if (Settings.animateBought()) DyeDrops.play(dye);
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to show purchase WOW! for {}", dye, error);
		}
	}

	private static Component auctionMessage(String dye) {
		Component message = PurchaseText.fromAuction(dye, lastBid);
		lastBid = null;
		return message;
	}
}
