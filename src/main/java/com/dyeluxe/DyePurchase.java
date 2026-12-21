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

	static final Set<String> PURCHASABLE = Set.of("Pure Black Dye", "Pure White Dye", "Chocolate Dye", "Bingo Blue Dye");

	private record Flavour(String opener, String price, ChatFormatting priceColor) {}

	private static final Map<String, Flavour> FLAVOUR = Map.of(
			"Pure Black Dye", new Flavour("A cookie-crumblingly expensive", "250,000 Bits", ChatFormatting.AQUA),
			"Pure White Dye", new Flavour("A cookie-crumblingly expensive", "250,000 Bits", ChatFormatting.AQUA),
			"Chocolate Dye", new Flavour("A deliciously expensive", "40,000,000,000 Chocolate", ChatFormatting.GOLD),
			"Bingo Blue Dye", new Flavour("A bingo-tastic", "500 Bingo Points", ChatFormatting.GOLD));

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
			if (overlay) return;
			String plain = DyeluxeText.plain(message);
			if (DyeluxeText.isOwn(plain)) return;
			onServerLine(plain);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Auras.tick();
			Pending p;
			while ((p = poll()) != null) show(client, p.dye(), p.verb());
		});

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> warmUp(client));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lastBid = null);
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> {
			Auras.reset();
			warmUp(client);
		});
	}

	static void onServerLine(String plain) {
		String line = plain.lines().filter(l -> !l.isBlank()).findFirst().orElse("").strip();
		onChat(line);
		Matcher m = PURCHASE_PATTERN.matcher(line);
		if (m.matches() && (m.group("verb").equals("bought") ? PURCHASABLE : CLAIMABLE).contains(m.group("dye"))) DyeCollection.ownDrop(m.group("dye"));
	}

	private static void warmUp(Minecraft client) {
		DyeJingle.preload(client);
		for (String dye : PURCHASABLE) DyeDropAnimation.prefetch(dye);
		for (String dye : CLAIMABLE) DyeDropAnimation.prefetch(dye);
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

	static void show(Minecraft client, String dye) {
		show(client, dye, "bought");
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

	static Component wowMessage(String dye) {
		return wowMessage(dye, "bought");
	}

	static Component purchaseMessage(String dye) {
		return purchaseMessage(dye, "bought");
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

	static Component hypixelWow(String dye, String verb) {
		String article = "AEIOU".indexOf(Character.toUpperCase(dye.charAt(0))) >= 0 ? "an" : "a";
		return Component.literal((verb.equals("lootshared") ? "§d§lSUPER WOW! " : "§d§lWOW! ")
				+ DyeluxeText.legacy(PlayerRank.component()) + "§f §6" + verb + " " + article + " "
				+ dyeColor(dye) + dye + "§6!");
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

	static void testDrop(Minecraft client, String dye, boolean lootshare, boolean gamba) {
		testDrop(client, dye, lootshare, gamba, false);
	}

	static void testDrop(Minecraft client, String dye, boolean lootshare, boolean gamba, boolean rng) {
		if (client.player == null) return;
		java.util.List<Component> lines = new java.util.ArrayList<>(dropMessages(dye, lootshare));
		if (rng && METERS.containsKey(dye)) lines.add(0, rngLine(dye));
		if (gamba) {
			var rng2 = java.util.concurrent.ThreadLocalRandom.current();
			boolean top = rng2.nextBoolean();
			boolean doubled = rng2.nextBoolean();
			lines.add(lines.size() - 2, fateLine(doubled));
			lines.add(top ? 0 : lines.size(), diceLine(dye, doubled));
		}
		if (DyeluxeSettings.testsToOthers() && !gamba) {
			for (Component line : lines) {
				if (DyeDropAnimation.onGameMessage(line, false)) client.gui.chatListener().handleSystemMessage(line, false);
			}
			DyeJingle.play();
			return;
		}
		DyeluxeText.testing = true;
		try {
			for (Component line : lines) {
				if (DyeDropAnimation.onGameMessage(line, false)) DyeluxeText.sendQuiet(line);
			}
		} finally {
			DyeluxeText.testing = false;
		}
		DyeJingle.play();
	}

	static Component diceLine(String dye, boolean doubled) {
		String article = "AEIOU".indexOf(Character.toUpperCase(dye.charAt(0))) >= 0 ? "an" : "a";
		return Component.literal((doubled ? "§a§lJACKPOT! §eYou just §a§lDOUBLED" : "§c§lWOMP WOMP! §eYou just §c§lDELETED")
				+ " §e" + article + " " + dyeColor(dye) + dye + "§e!");
	}

	static Component fateLine(boolean doubled) {
		return Component.literal((doubled ? "§eMiraculously, this item was §a§lDOUBLED" : "§eTragically, this item was §c§lDELETED")
				+ " §eby their §6High Class Archfiend Helmet§e!");
	}

	static final java.util.Map<String, String> METERS = java.util.Map.ofEntries(
			java.util.Map.entry("Matcha Dye", "Revenant Horror"),
			java.util.Map.entry("Brick Red Dye", "Tarantula Broodfather"),
			java.util.Map.entry("Celeste Dye", "Sven Packmaster"),
			java.util.Map.entry("Byzantium Dye", "Voidgloom Seraph"),
			java.util.Map.entry("Sangria Dye", "Riftstalker Bloodfiend"),
			java.util.Map.entry("Flame Dye", "Inferno Demonlord"),
			java.util.Map.entry("Nadeshiko Dye", "Experimentation Table"),
			java.util.Map.entry("Livid Dye", "Catacombs (M5)"),
			java.util.Map.entry("Necron Dye", "Catacombs (M7)"),
			java.util.Map.entry("Jade Dye", "Crystal Nucleus"),
			java.util.Map.entry("Frostbitten Dye", "Frozen Corpses"));

	static Component rngLine(String dye) {
		return Component.literal("§d§lRNG METER! §dReselected the " + dyeColor(dye) + dye + " §dfor §5" + METERS.getOrDefault(dye, "Crystal Nucleus")
				+ " RNG Meter! §e§lCLICK HERE §dto select a new drop!");
	}

	static java.util.List<Component> dropMessages(String dye, boolean lootshare) {
		Component odds = Component.empty()
				.append(Component.literal("An unbelievable ").withStyle(ChatFormatting.GRAY))
				.append(Component.literal("1").withStyle(ChatFormatting.GREEN))
				.append(Component.literal("/").withStyle(ChatFormatting.DARK_GRAY))
				.append(Component.literal("1").withStyle(ChatFormatting.GREEN))
				.append(Component.literal(" (100%)").withStyle(ChatFormatting.DARK_GRAY))
				.append(Component.literal(" chance! ").withStyle(ChatFormatting.GRAY))
				.append(Component.literal("(+0" + magicFindIcon() + " Magic Find)").withStyle(ChatFormatting.AQUA));
		Component vincent = Component.literal("Talk to Vincent in the Artist's Abode to learn more about this dye!")
				.withStyle(ChatFormatting.YELLOW);
		return java.util.List.of(Component.literal(""), hypixelWow(dye, lootshare ? "lootshared" : "found"), odds,
				vincent, Component.literal(""));
	}

	static String magicFindIcon() {
		var server = Minecraft.getInstance().getCurrentServer();
		boolean hypixel = server != null && server.ip.toLowerCase(java.util.Locale.ROOT).contains("hypixel");
		return hypixel ? String.valueOf((char) 0xE01A) : "★";
	}

	static ChatFormatting dyeColor(String dye) {
		Character code = NeuRepo.color(dye);
		ChatFormatting color = code == null ? null : ChatFormatting.getByCode(code);
		return color != null ? color : ChatFormatting.WHITE;
	}
}
