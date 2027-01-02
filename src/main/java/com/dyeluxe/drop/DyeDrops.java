package com.dyeluxe.drop;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.aura.Auras;
import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dye.DyeCollection;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.hypixel.Hypixel;
import com.dyeluxe.skill.SkillDrops;
import com.dyeluxe.pirate.DyeExtras;
import com.dyeluxe.pirate.HeldChat;
import com.dyeluxe.pirate.PiratePopup;
import com.dyeluxe.dungeon.drop.DungeonDrops;
import com.dyeluxe.kuudra.KuudraDrops;
import com.dyeluxe.slayer.SlayerDrops;
import com.dyeluxe.totem.PopMode;
import com.dyeluxe.totem.TotemPop;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class DyeDrops {
	private static final RecentHelmetResults HELMET_RESULTS = new RecentHelmetResults();

	private DyeDrops() {}

	public static boolean onServerMessage(Component message) {
		if (!Hypixel.featuresOn()) return true;
		DyeCollection.onMessage(message);
		DungeonDrops.onMessage(message);
		KuudraDrops.onMessage(message);
		if (!SlayerDrops.showInChat(message) || !SkillDrops.showInChat(message)) return false;
		return showInChat(message, true);
	}

	static boolean showInChat(Component message, boolean fromServer) {
		boolean show = shouldShow(message, fromServer);
		if (show) {
			HeldChat.showWaitingBlankLine();
			HeldChat.rememberLastShown(ChatText.plain(message));
		}
		return show;
	}

	private static boolean shouldShow(Component message, boolean fromServer) {
		try {
			if (Minecraft.getInstance().player == null) return true;
			String plain = ChatText.plain(message);
			if (ChatText.tooLong(plain) || ChatText.isOwn(plain)) return true;
			boolean hideForNow = Settings.animation() == Settings.Animation.PIRATE && Settings.hideDropMessage();
			if (plain.isBlank()) return shouldShowBlankLine(message, hideForNow);
			return shouldShowText(message, DropMessage.read(plain), fromServer, hideForNow);
		} catch (Exception error) {
			logFailure(error);
			return true;
		}
	}

	private static boolean shouldShowBlankLine(Component message, boolean hideForNow) {
		if (!hideForNow) return true;
		if (!HeldChat.holdBlankAfterDrop(message)) HeldChat.holdBlankBeforeDrop(message);
		return false;
	}

	private static boolean shouldShowText(Component message, DropMessage read, boolean fromServer, boolean hideForNow) {
		if (read.helmetResultAbove() != null) onHelmetResult(read.helmetResultAbove(), fromServer);
		if (hideForNow && read.comesBeforeDrop()) {
			HeldChat.holdLineBeforeDrop(message);
			return false;
		}

		FoundDye found = read.foundDye();
		if (found == null) {
			boolean held = hideForNow && HeldChat.holdLineAfterDrop(message, read.line());
			return !held;
		}

		boolean foundByMe = found.player().equals(Minecraft.getInstance().getUser().getName());
		if (!foundByMe) {
			onOtherPlayersDye(found);
			return true;
		}

		onMyDye(found, read.helmetResultBelow(), fromServer);
		PopMode result = HELMET_RESULTS.take(found.dye());
		if (hideForNow) {
			HeldChat.holdDrop(message);
			playOrShowChat(found, result);
			return false;
		}
		play(found.dye(), result, found.lootshared());
		return true;
	}

	private static void onOtherPlayersDye(FoundDye found) {
		HeldChat.stopExpectingLines();
		Minecraft client = Minecraft.getInstance();
		if (Settings.auraOthers() && client.level != null) Auras.startOn(found.dye(), otherPlayer(client, found.player()));
	}

	private static Player otherPlayer(Minecraft client, String name) {
		for (Player player : client.level.players()) {
			if (player != client.player && name.equals(player.getGameProfile().name())) return player;
		}
		return null;
	}

	private static void onMyDye(FoundDye found, DyeHelmetResult resultBelow, boolean fromServer) {
		if (fromServer) DyeCollection.ownDrop(found.dye());
		if (resultBelow != null) onHelmetResult(resultBelow, fromServer);
	}

	private static void onHelmetResult(DyeHelmetResult result, boolean fromServer) {
		String dye = result.dye();
		boolean doubled = result.doubled();
		if (fromServer) DyeCollection.helmetResult(dye, doubled);
		if (!Settings.archfiendHelmet()) return;
		boolean changedPlayingAnimation = TotemPop.changeResultLate(dye, doubled) || PiratePopup.changeResultLate(dye, doubled);
		if (!changedPlayingAnimation) HELMET_RESULTS.remember(result);
	}

	private static void playOrShowChat(FoundDye found, PopMode result) {
		try {
			play(found.dye(), result, found.lootshared());
		} catch (Exception error) {
			logFailure(error);
			HeldChat.releaseNow();
		}
	}

	private static void logFailure(Exception error) {
		Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play dye drop animation", error);
	}

	public static void play(String dye) {
		play(dye, PopMode.NONE, false);
	}

	static void preview(String dye, PopMode result) {
		animate(Minecraft.getInstance(), dye, result, false, false);
	}

	private static void play(String dye, PopMode result, boolean lootshared) {
		Minecraft client = Minecraft.getInstance();
		if (client.isSameThread()) animate(client, dye, result, lootshared, true);
		else client.execute(() -> animate(client, dye, result, lootshared, true));
	}

	private static void animate(Minecraft client, String dye, PopMode result, boolean lootshared, boolean screenshot) {
		if (client.player == null) return;
		switch (Settings.animation()) {
			case TOTEM -> {
				TotemPop.play(client, DyeLooks.stack(dye), dye, result, lootshared);
				if (screenshot) TotemPop.takeScreenshotSoon();
				startAura(dye);
			}
			case PIRATE -> PiratePopup.play(dye, DyeLooks.hexOf(dye), result, lootshared,
					new DyeExtras(dye, Settings.auraParticles(), screenshot));
			case NONE -> startAura(dye);
		}
	}

	private static void startAura(String dye) {
		if (Settings.auraParticles()) Auras.start(dye);
	}
}
