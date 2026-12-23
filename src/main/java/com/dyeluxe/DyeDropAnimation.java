package com.dyeluxe;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.serialization.JsonOps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

public final class DyeDropAnimation {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	static final Pattern DROP_PATTERN = Pattern.compile(
			"(?:SUPER )?WOW! (?:\\[[^\\]]+] )?(?<player>[A-Za-z0-9_]+) (?:found|lootshared) (?:a|an) (?<dye>[A-Za-z ]+ Dye)(?: #[\\d,]+)?!");

	static final Pattern DICE_PATTERN = Pattern.compile(
			"(?:JACKPOT!|WOMP WOMP!) You just (?<what>DOUBLED|DELETED) (?:a|an) (?<dye>[A-Za-z ]+ Dye)!");

	static final Pattern RNG_PATTERN = Pattern.compile("RNG METER! Reselected the [A-Za-z ]+ Dye for .*");

	private DyeDropAnimation() {}

	private static boolean fromServer;

	public static boolean onServerMessage(Component message) {
		if (!Hypixel.featuresOn()) return true;
		SlayerDrops.onMessage(message);
		fromServer = true;
		try {
			return onGameMessage(message);
		} finally {
			fromServer = false;
		}
	}

	public static boolean onGameMessage(Component message) {
		boolean show = decide(message);
		if (show) {
			PiratePopup.flushBlank();
			PiratePopup.noteShown(DyeluxeText.plain(message));
		}
		return show;
	}

	private static boolean decide(Component message) {
		try {
			Minecraft client = Minecraft.getInstance();
			if (client.player == null) return true;

			String plain = DyeluxeText.plain(message);
			if (DyeluxeText.isOwn(plain)) return true;
			boolean hiding = DyeluxeSettings.animation() == DyeluxeSettings.Animation.PIRATE && DyeluxeSettings.hideDropMessage();
			if (plain.isBlank()) {
				if (!hiding) return true;
				if (PiratePopup.holdBlank(message)) return false;
				PiratePopup.pendBlank(message);
				return false;
			}
			java.util.List<String> lines = plain.lines().filter(l -> !l.isBlank()).map(String::strip).toList();
			String first = lines.isEmpty() ? "" : lines.get(0);
			Matcher dice = DICE_PATTERN.matcher(first);
			if (dice.matches()) {
				if (fromServer) DyeCollection.archfiendDice(dice.group("dye"), dice.group("what").equals("DOUBLED"));
				noteDice(dice.group("dye"), dice.group("what").equals("DOUBLED"));
				if (lines.size() > 1) first = lines.get(1);
				else if (hiding) {
					PiratePopup.holdDice(message);
					return false;
				}
			}
			if (hiding && RNG_PATTERN.matcher(first).matches()) {
				PiratePopup.holdDice(message);
				return false;
			}
			Matcher diceUnder = !dice.matches() && lines.size() > 1 ? DICE_PATTERN.matcher(lines.get(1)) : null;
			if (diceUnder != null && !diceUnder.matches()) diceUnder = null;
			Matcher matcher = DROP_PATTERN.matcher(first);
			if (!matcher.matches()) return !(hiding && PiratePopup.holdFollower(message, first));
			if (!matcher.group("player").equals(client.getUser().getName())) {
				PiratePopup.otherDrop();
				if (DyeluxeSettings.auraOthers() && client.level != null) {
					String name = matcher.group("player"), dye = matcher.group("dye");
					net.minecraft.world.entity.Entity found = null;
					for (var p : client.level.players()) {
						if (p != client.player && name.equals(p.getGameProfile().name())) {
							found = p;
							break;
						}
					}
					if (found == null && client.hasSingleplayerServer()) {
						for (var e : client.level.entitiesForRendering()) {
							if (e instanceof net.minecraft.world.entity.decoration.Mannequin && e.hasCustomName()
									&& name.equals(e.getCustomName().getString())) {
								found = e;
								break;
							}
						}
					}
					Auras.startOn(dye, found);
				}
				return true;
			}

			if (fromServer) {
				DyeCollection.ownDrop(matcher.group("dye"));
				if (diceUnder != null) DyeCollection.archfiendDice(diceUnder.group("dye"), diceUnder.group("what").equals("DOUBLED"));
			}
			if (diceUnder != null) noteDice(diceUnder.group("dye"), diceUnder.group("what").equals("DOUBLED"));
			TotemDice.Mode diceMode = takeDice(matcher.group("dye"));
			PiratePopup.nextLootshared = first.startsWith("SUPER WOW!");
			TotemDice.nextLoot = PiratePopup.nextLootshared;

			if (hiding) {
				PiratePopup.holdMessage(message, plain);
				try {
					play(matcher.group("dye"), diceMode);
				} catch (Exception e) {
					LOGGER.error("[Dyeluxe] Failed to play dye drop animation", e);
					PiratePopup.releaseNow();
				}
				return false;
			}
			play(matcher.group("dye"), diceMode);
		} catch (Exception e) {
			LOGGER.error("[Dyeluxe] Failed to play dye drop animation", e);
		}
		return true;
	}

	public static void play(String dyeName) {
		play(dyeName, TotemDice.Mode.NONE);
	}

	static void play(String dyeName, TotemDice.Mode dice) {
		Minecraft client = Minecraft.getInstance();
		Runnable run = () -> {
			if (client.player == null) return;
			switch (DyeluxeSettings.animation()) {
				case TOTEM -> {
					TotemDice.play(client, createDyeStack(dyeName), dyeName, dice);
					startAura(dyeName);
				}
				case PIRATE -> PiratePopup.play(dyeName, hexOf(dyeName), false, DyeluxeSettings.auraParticles(), dice);
				case NONE -> startAura(dyeName);
			}
			PiratePopup.nextLootshared = false;
			TotemDice.nextLoot = false;
		};
		if (client.isSameThread()) run.run();
		else client.execute(run);
	}

	private static final java.util.Map<String, long[]> DICE = new java.util.HashMap<>();
	private static final long DICE_WAIT = 1_000_000_000L;

	private static void noteDice(String dye, boolean doubled) {
		if (!DyeluxeSettings.archfiendHelmet()) return;
		if (TotemDice.late(dye, doubled) || PiratePopup.late(dye, doubled)) return;
		DICE.put(dye, new long[] {doubled ? 1 : 0, System.nanoTime()});
	}

	private static TotemDice.Mode takeDice(String dye) {
		long now = System.nanoTime();
		DICE.values().removeIf(d -> now - d[1] > DICE_WAIT);
		long[] d = DICE.remove(dye);
		return d == null ? TotemDice.Mode.NONE : d[0] == 1 ? TotemDice.Mode.DOUBLED : TotemDice.Mode.DELETED;
	}

	static void startAura(String dyeName) {
		if (DyeluxeSettings.auraParticles()) Auras.start(dyeName);
	}

	static int hexOf(String dyeName) {
		return hexOf(dyeName, 0xFFFFFF);
	}

	static int hexOf(String dyeName, int fallback) {
		Integer hex = NeuRepo.hexes().get(dyeName);
		if (hex != null) return hex;
		Character code = NeuRepo.color(dyeName);
		net.minecraft.ChatFormatting f = code == null ? null : net.minecraft.ChatFormatting.getByCode(code);
		net.minecraft.network.chat.TextColor tc = f == null ? null : net.minecraft.network.chat.TextColor.fromLegacyFormat(f);
		return tc != null ? tc.getValue() : fallback;
	}

	static ItemStack createDyeStack(String dyeName) {
		String texture = NeuRepo.texture(dyeName);

		if (texture == null) return new ItemStack(Items.DYE.white());

		ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
		stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile(dyeName, texture)));
		return stack;
	}

	static GameProfile profile(String dyeName, String texture) {
		PropertyMap properties = ExtraCodecs.PROPERTY_MAP
				.parse(JsonOps.INSTANCE, JsonParser.parseString("[{\"name\":\"textures\",\"value\":\"" + texture + "\"}]"))
				.getOrThrow();
		return new GameProfile(UUID.nameUUIDFromBytes(dyeName.getBytes(java.nio.charset.StandardCharsets.UTF_8)), "dye", properties);
	}

	public static void prefetch(String dyeName) {
		try {
			String texture = NeuRepo.texture(dyeName);
			if (texture != null) Minecraft.getInstance().getSkinManager().get(profile(dyeName, texture));
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not prefetch the {} head", dyeName, e);
		}
	}
}
