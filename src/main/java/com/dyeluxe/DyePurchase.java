package com.dyeluxe;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class DyePurchase {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	private record Flavour(String opener, String price, ChatFormatting priceColor) {}

	private static final Map<String, Flavour> FLAVOUR = Map.of(
			"Pure Black Dye", new Flavour("A cookie-crumblingly expensive", "250,000 Bits", ChatFormatting.AQUA),
			"Pure White Dye", new Flavour("A cookie-crumblingly expensive", "250,000 Bits", ChatFormatting.AQUA),
			"Chocolate Dye", new Flavour("A deliciously expensive", "40,000,000,000 Chocolate", ChatFormatting.GOLD),
			"Bingo Blue Dye", new Flavour("A bingo-tastic", "500 Bingo Points", ChatFormatting.GOLD));

	static final Set<String> PURCHASABLE = FLAVOUR.keySet();

	static final Set<String> CLAIMABLE = Set.of("Dark Purple Dye");

	static final Pattern SIRIUS_BID = Pattern.compile("\\[NPC\\] Sirius: (?:\\[[^\\]]+\\] )?(?<name>\\w+) placed a bid of (?<coins>[\\d,]+) Coins!");

	static final Pattern OWN_BID = Pattern.compile("You have placed a bid of (?<coins>[\\d,]+) Coins!");

	private static volatile String lastBid;

	static final Pattern PURCHASE_PATTERN = Pattern.compile(
			"You (?<verb>bought|claimed) (?<dye>[A-Za-z ]+ Dye)(?: x[\\d,]+)?(?: for [^!]+)?!");

	private record Pending(String dye, String verb) {}

	private static final Queue<Pending> PENDING = new ArrayDeque<>();

	private DyePurchase() {}

	public static void init() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay || !Hypixel.featuresOn()) return;
			String plain = DyeluxeText.plain(message);
			if (DyeluxeText.tooLong(plain) || DyeluxeText.isOwn(plain)) return;
			onServerLine(plain);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Auras.tick();
			Pending p;
			while ((p = poll()) != null) show(client, p.dye(), p.verb());
		});

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> DyeJingle.preload(client));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lastBid = null);
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> {
			Auras.reset();
			DyeJingle.preload(client);
		});
	}

	static void onServerLine(String plain) {
		String line = plain.lines().filter(l -> !l.isBlank()).findFirst().orElse("").strip();
		onChat(line);
		Matcher m = PURCHASE_PATTERN.matcher(line);
		if (m.matches() && (m.group("verb").equals("bought") ? PURCHASABLE : CLAIMABLE).contains(m.group("dye"))) DyeCollection.ownDrop(m.group("dye"));
	}

	static void onChat(String plain) {
		Matcher bid = SIRIUS_BID.matcher(plain);
		if (bid.matches()) {
			var player = Minecraft.getInstance().player;
			if (player != null && bid.group("name").equalsIgnoreCase(player.getName().getString())) lastBid = bid.group("coins");
			return;
		}
		Matcher own = OWN_BID.matcher(plain);
		if (own.matches()) {
			lastBid = own.group("coins");
			return;
		}
		Matcher matcher = PURCHASE_PATTERN.matcher(plain);
		if (!matcher.matches()) return;
		String dye = matcher.group("dye"), verb = matcher.group("verb");
		if (verb.equals("bought") ? PURCHASABLE.contains(dye) : CLAIMABLE.contains(dye)) {
			synchronized (PENDING) { PENDING.add(new Pending(dye, verb)); }
		}
	}

	private static Pending poll() {
		synchronized (PENDING) { return PENDING.poll(); }
	}

	static void show(Minecraft client, String dye, String verb) {
		try {
			if (client.player == null) return;
			if (DyeluxeSettings.purchaseMessage()) {
				DyeluxeText.sendQuiet(verb.equals("claimed") ? auctionMessage(dye, lastBid) : purchaseMessage(dye, verb));
				DyeJingle.play();
			}
			if (DyeluxeSettings.animateBought()) DyeDropAnimation.play(dye);
		} catch (Exception e) {
			LOGGER.error("[Dyeluxe] Failed to show purchase WOW! for {}", dye, e);
		}
	}

	static Component auctionMessage(String dye, String bid) {
		MutableComponent message = Component.empty().append("\n").append(wowMessage(dye, "bought"));
		if (bid != null) {
			message.append(Component.literal("\nThey won the bid with ").withStyle(ChatFormatting.GRAY))
					.append(Component.literal(bid + " Coins").withStyle(ChatFormatting.GOLD))
					.append(Component.literal("!").withStyle(ChatFormatting.GRAY));
		}
		lastBid = null;
		message.append(Component.literal("\nTalk to Vincent in the Artist's Abode to learn more about this dye!").withStyle(ChatFormatting.YELLOW));
		return message.append("\n");
	}

	static Component purchaseMessage(String dye, String verb) {
		MutableComponent message = Component.empty().append("\n").append(wowMessage(dye, verb));
		Flavour flavour = FLAVOUR.get(dye);
		if (flavour != null) {
			message.append(Component.literal("\n" + flavour.opener() + " ").withStyle(ChatFormatting.GRAY))
					.append(Component.literal(flavour.price()).withStyle(flavour.priceColor()))
					.append(Component.literal(" purchase!").withStyle(ChatFormatting.GRAY));
		}
		message.append(Component.literal("\nTalk to Vincent in the Artist's Abode to learn more about this dye!").withStyle(ChatFormatting.YELLOW));
		return message.append("\n");
	}

	static Component wowMessage(String dye, String verb) {
		String article = "AEIOU".indexOf(Character.toUpperCase(dye.charAt(0))) >= 0 ? "an" : "a";
		MutableComponent message = Component.empty();
		message.append(Component.literal(verb.equals("lootshared") ? "SUPER WOW! " : "WOW! ").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
		message.append(PlayerRank.component());
		message.append(Component.literal(" " + verb + " " + article + " ").withStyle(ChatFormatting.GOLD));
		message.append(Component.literal(dye).withStyle(dyeColor(dye)));
		message.append(Component.literal("!").withStyle(ChatFormatting.GOLD));
		return message;
	}

	static ChatFormatting dyeColor(String dye) {
		Character code = NeuRepo.color(dye);
		ChatFormatting color = code == null ? null : ChatFormatting.getByCode(code);
		return color != null ? color : ChatFormatting.WHITE;
	}
}
