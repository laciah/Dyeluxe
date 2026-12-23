package com.dyeluxe;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class DyeDebug {
	private DyeDebug() {}

	private static boolean off(FabricClientCommandSource source) {
		if (DyeluxeSettings.devMode()) return false;
		source.sendFeedback(prefix().append(Component.literal("Turn on Debug Options in /dyeluxe to use this")));
		return true;
	}

	public static void init() {
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> auctionTick());
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (DyeluxeSettings.devMode()) tell(statusLine());
		}));

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
			var node = dispatcher.register(command());
			dispatcher.register(ClientCommands.literal("dl").executes(node.getCommand()).redirect(node));
		});
	}

	private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> command() {
		return ClientCommands.literal("dyeluxe")
						.executes(ctx -> {
							DyeluxeScreen.openNextTick();
							return 1;
						})
						.then(ClientCommands.literal("refreshrepo").executes(ctx -> {
							refresh(ctx.getSource());
							return 1;
						}))
						.then(ClientCommands.literal("repo").executes(ctx -> {
							if (off(ctx.getSource())) return 0;
							showStatus(ctx.getSource());
							return 1;
						}))
						.then(ClientCommands.literal("rank").executes(ctx -> {
							if (off(ctx.getSource())) return 0;
							showRank(ctx.getSource());
							return 1;
						}))
						.then(ClientCommands.literal("test")
								.then(ClientCommands.argument("dye", StringArgumentType.word())
										.suggests((ctx, builder) -> {
											List<String> keys = new ArrayList<>();
											for (String n : DyeluxeScreen.listedNames()) keys.add(key(n));
											return SharedSuggestionProvider.suggest(keys, builder);
										})
										.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), false, false, false))
										.then(ClientCommands.literal("rng")
												.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), false, false, true)))
										.then(ClientCommands.literal("gamba")
												.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), false, true, false))
												.then(ClientCommands.literal("rng")
														.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), false, true, true))))
										.then(ClientCommands.literal("lootshare")
												.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), true, false, false))
												.then(ClientCommands.literal("rng")
														.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), true, false, true)))
												.then(ClientCommands.literal("gamba")
														.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), true, true, false))
														.then(ClientCommands.literal("rng")
																.executes(ctx -> testDye(ctx.getSource(), StringArgumentType.getString(ctx, "dye"), true, true, true)))))))
						.then(ClientCommands.literal("slayer")
								.then(ClientCommands.argument("drops", StringArgumentType.greedyString())
										.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Arrays.stream(SlayerDrops.Drop.values()).map(SlayerDrops.Drop::key),
												builder.createOffset(builder.getStart() + builder.getRemaining().lastIndexOf(' ') + 1)))
										.executes(ctx -> testSlayer(ctx.getSource(), StringArgumentType.getString(ctx, "drops")))))
						.then(ClientCommands.literal("testbuy")
								.then(ClientCommands.literal("pureblack").executes(ctx -> buy(ctx.getSource(), "Pure Black Dye")))
								.then(ClientCommands.literal("purewhite").executes(ctx -> buy(ctx.getSource(), "Pure White Dye")))
								.then(ClientCommands.literal("chocolate").executes(ctx -> buy(ctx.getSource(), "Chocolate Dye")))
								.then(ClientCommands.literal("bingoblue").executes(ctx -> buy(ctx.getSource(), "Bingo Blue Dye"))))
						.then(ClientCommands.literal("darkpurple").executes(ctx -> darkAuction(ctx.getSource())));
	}

	private static String key(String dyeName) {
		return PiratePopup.shortName(dyeName).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	private static int testDye(FabricClientCommandSource source, String arg, boolean lootshare, boolean gamba, boolean rng) {
		if (off(source)) return 0;
		String want = arg.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
		for (String n : DyeluxeScreen.listedNames()) {
			if (!key(n).equals(want)) continue;
			if (DyePurchase.PURCHASABLE.contains(n)) {
				if (!lootshare && !gamba && !rng) return buy(source, n);
				if (gamba) {
					source.sendFeedback(prefix().append(Component.literal(PiratePopup.shortName(n) + " is bought, not dropped, so the dice can't roll on it")));
					return 0;
				}
				source.sendFeedback(prefix().append(Component.literal(PiratePopup.shortName(n) + " is bought, not dropped, so it can't be lootshared")));
				return 0;
			}
			if (rng && !DyePurchase.METERS.containsKey(n)) {
				source.sendFeedback(prefix().append(Component.literal(PiratePopup.shortName(n) + " isn't on any RNG Meter, so it never drops with that line")));
				return 0;
			}
			return test(source, () -> DyePurchase.testDrop(source.getClient(), n, lootshare, gamba, rng));
		}
		source.sendFeedback(prefix().append(Component.literal("No dye called \"" + arg + "\" in the list")));
		return 0;
	}

	private static int testSlayer(FabricClientCommandSource source, String args) {
		if (off(source)) return 0;
		List<SlayerDrops.Drop> drops = new ArrayList<>();
		for (String arg : args.strip().split("\\s+")) {
			SlayerDrops.Drop d = SlayerDrops.byKey(arg);
			if (d != null) drops.add(d);
			else source.sendFeedback(prefix().append(Component.literal("No slayer drop called \"" + arg + "\" in the list")));
		}
		return drops.isEmpty() ? 0 : test(source, () -> drops.forEach(d -> SlayerDrops.test(source.getClient(), d)));
	}

	private static int buy(FabricClientCommandSource source, String dye) {
		return test(source, () -> {
			Component bought = Component.literal("You bought ").withStyle(ChatFormatting.GREEN)
					.append(Component.literal(dye).withStyle(DyePurchase.dyeColor(dye)))
					.append(Component.literal("!").withStyle(ChatFormatting.GREEN));
			if (DyeluxeSettings.testsToOthers()) DyeluxeText.send(bought);
			else DyeluxeText.sendQuiet(bought);
			DyePurchase.onChat("You bought " + dye + "!");
		});
	}

	private static final List<String> BIDDERS = List.of("zj2", "Derailious", "im_a_squid_kid");

	private static final java.util.ArrayDeque<Object[]> AUCTION = new java.util.ArrayDeque<>();
	private static long auctionTick;

	private static int darkAuction(FabricClientCommandSource source) {
		return test(source, () -> {
			var player = source.getClient().player;
			if (player == null) return;
			var rng = java.util.concurrent.ThreadLocalRandom.current();
			String me = player.getName().getString(), dye = "Dark Purple Dye";
			int n = 6;
			long[] bids = new long[n];
			bids[n - 1] = rng.nextLong(5_000_000L, Integer.MAX_VALUE + 1L);
			for (int i = n - 2; i >= 0; i--) bids[i] = Math.max(10_000L, (long) (bids[i + 1] * (1 - rng.nextDouble(.02, .10))) / 10_000 * 10_000);
			bids[n - 1] = Math.max(bids[n - 1] / 10_000 * 10_000, bids[n - 2] + 10_000);
			synchronized (AUCTION) {
				AUCTION.clear();
				String lastOther = null;
				for (int i = 0; i < n; i++) {
					String coins = String.format(Locale.ROOT, "%,d", bids[i]);
					String who;
					if (i % 2 == 1) who = me;
					else {
						do who = BIDDERS.get(rng.nextInt(BIDDERS.size())); while (who.equals(lastOther));
						lastOther = who;
					}
					long at = auctionTick + 20L * (i + 1);
					if (who.equals(me)) {
						AUCTION.add(new Object[] {at, Component.literal("You have placed a bid of ").withStyle(ChatFormatting.GREEN)
								.append(Component.literal(coins + " Coins").withStyle(ChatFormatting.GOLD))
								.append(Component.literal("!").withStyle(ChatFormatting.GREEN))});
					}
					ChatFormatting nameColour = who.equals("zj2") || who.equals(me) ? ChatFormatting.GOLD : ChatFormatting.RED;
					AUCTION.add(new Object[] {at, Component.literal("[NPC] Sirius: ").withStyle(ChatFormatting.GOLD)
							.append(Component.literal(who).withStyle(nameColour))
							.append(Component.literal(" placed a bid of ").withStyle(ChatFormatting.WHITE))
							.append(Component.literal(coins + " Coins!").withStyle(ChatFormatting.GOLD))});
				}
				AUCTION.add(new Object[] {auctionTick + 20L * (n + 3), Component.literal("You claimed ").withStyle(ChatFormatting.GREEN)
						.append(Component.literal(dye + "!").withStyle(ChatFormatting.GOLD))});
			}
		});
	}

	private static void auctionTick() {
		auctionTick++;
		while (true) {
			Component line;
			synchronized (AUCTION) {
				Object[] next = AUCTION.peek();
				if (next == null || (long) next[0] > auctionTick) return;
				AUCTION.poll();
				line = (Component) next[1];
			}
			if (DyeluxeSettings.testsToOthers()) DyeluxeText.send(line);
			else DyeluxeText.sendQuiet(line);
			DyePurchase.onChat(DyeluxeText.plain(line));
		}
	}

	private static int test(FabricClientCommandSource source, Runnable run) {
		if (off(source)) return 0;
		source.getClient().execute(run);
		return 1;
	}

	private static MutableComponent prefix() {
		return DyeluxeText.prefix();
	}

	static Component statusLine() {
		if (!DyeluxeSettings.devMode()) {
			return NeuRepo.state() == NeuRepo.State.LOADED
					? prefix().append(Component.literal("NEU repo loaded"))
					: prefix().append(Component.literal("NEU repo failed to load").withStyle(ChatFormatting.RED));
		}
		return switch (NeuRepo.state()) {
			case LOADED -> prefix().append(Component.literal("NEU repo loaded"))
					.append(Component.literal(" (" + NeuRepo.dyeCount() + " dyes, commit " + NeuRepo.shortCommit() + ", from " + NeuRepo.source() + ")").withStyle(ChatFormatting.GRAY));
			case LOADING -> prefix().append(Component.literal("NEU repo still loading"))
					.append(Component.literal(NeuRepo.dyeCount() > 0 ? " (using " + NeuRepo.dyeCount() + " cached dyes meanwhile)" : "").withStyle(ChatFormatting.GRAY));
			case FAILED -> prefix().append(Component.literal("NEU repo failed to load: " + NeuRepo.lastError()).withStyle(ChatFormatting.RED))
					.append(Component.literal(" Try /dyeluxe refreshrepo").withStyle(ChatFormatting.GRAY));
			case NOT_LOADED -> prefix().append(Component.literal("NEU repo not loaded").withStyle(ChatFormatting.RED));
		};
	}

	private static void showStatus(FabricClientCommandSource source) {
		Consumer<Component> out = source::sendFeedback;
		out.accept(prefix().append(Component.literal("NEU repo status").withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)));
		out.accept(row("State", NeuRepo.state().name(), switch (NeuRepo.state()) {
			case LOADED -> ChatFormatting.GREEN;
			case LOADING -> ChatFormatting.YELLOW;
			default -> ChatFormatting.RED;
		}));
		out.accept(row("Dyes", String.valueOf(NeuRepo.dyeCount()), ChatFormatting.WHITE));
		out.accept(row("Commit", NeuRepo.shortCommit(), ChatFormatting.WHITE));
		out.accept(row("Source", NeuRepo.source() == null ? "none" : NeuRepo.source(), ChatFormatting.WHITE));
		out.accept(row("Updated", ago(NeuRepo.loadedAt()), ChatFormatting.WHITE));
		out.accept(row("Last download", NeuRepo.lastDownloaded() + " dye files", ChatFormatting.WHITE));
		if (NeuRepo.lastError() != null) out.accept(row("Last error", NeuRepo.lastError(), ChatFormatting.RED));
		out.accept(row("Cache", NeuRepo.cacheFile().toString(), ChatFormatting.DARK_GRAY));
	}

	private static void refresh(FabricClientCommandSource source) {
		if (NeuRepo.isLoading()) {
			source.sendFeedback(prefix().append(Component.literal("Already refreshing, wait a moment")));
			return;
		}
		source.sendFeedback(prefix().append(Component.literal(DyeluxeSettings.devMode() ? "Refreshing NEU repo (all dye files)..." : "Refreshing NEU repo")));
		Minecraft client = source.getClient();
		NeuRepo.load(true).whenComplete((ignored, error) -> client.execute(() -> tell(statusLine())));
	}

	private static void showRank(FabricClientCommandSource source) {
		PlayerRank.scanTabAndNametag();
		source.sendFeedback(prefix().append(Component.literal(PlayerRank.sourcesDebug()).withStyle(ChatFormatting.DARK_GRAY)));
		if (PlayerRank.isLearned()) {
			source.sendFeedback(prefix().append(Component.literal("Your rank (from " + PlayerRank.learnedFrom() + ", seen " + ago(PlayerRank.learnedAt()) + "): ").withStyle(ChatFormatting.GRAY))
					.append(PlayerRank.component())
					.append(Component.literal("  " + PlayerRank.describe()).withStyle(ChatFormatting.GRAY)));
		} else {
			source.sendFeedback(prefix().append(Component.literal("Rank not found in your tab list or nametag. Rejoin Hypixel, or run /dyeluxe rank again once the tab list has loaded. Until then: "))
					.append(PlayerRank.component()));
		}
	}

	private static Component row(String label, String value, ChatFormatting valueColor) {
		return Component.literal("  " + label + ": ").withStyle(ChatFormatting.GRAY)
				.append(Component.literal(value).withStyle(valueColor));
	}

	private static String ago(Instant time) {
		if (time == null) return "never";
		long seconds = Duration.between(time, Instant.now()).toSeconds();
		if (seconds < 60) return seconds + "s ago";
		if (seconds < 3600) return seconds / 60 + "m ago";
		return seconds / 3600 + "h " + (seconds % 3600) / 60 + "m ago";
	}

	private static void tell(Component message) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null) DyeluxeText.send(message);
	}
}
