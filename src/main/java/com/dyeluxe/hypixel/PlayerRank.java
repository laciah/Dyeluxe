package com.dyeluxe.hypixel;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.chat.ChatText;
import com.dyeluxe.chat.TextPiece;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public final class PlayerRank {
	private static volatile LearnedRank rank;
	private static boolean borrowed;
	private static boolean checked;

	private PlayerRank() {}

	public static void init() {
		rank = RankFile.load();
		TabListRank.init();
	}

	public static boolean isLearned() {
		return mine() != null;
	}

	static LearnedRank mine() {
		LearnedRank known = rank;
		return known != null && myName().equals(known.player()) ? known : null;
	}

	public static MutableComponent component() {
		LearnedRank mine = mine();
		return mine == null ? Component.literal(myName()).withStyle(ChatFormatting.GRAY) : mine.component();
	}

	public static boolean learn(Component message, String from) {
		try {
			Minecraft client = Minecraft.getInstance();
			if (client.player == null || client.hasSingleplayerServer()) return false;
			String plain = ChatText.plain(message);
			if (ChatText.tooLong(plain) || ChatText.isOwn(plain)) return false;

			String name = myName();
			List<TextPiece> found = RankText.find(message, name);
			if (found == null) return false;

			remember(name, found, from);
			checked = true;
			return true;
		} catch (Exception error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not read rank from {}", from, error);
			return false;
		}
	}

	private static void remember(String name, List<TextPiece> found, String from) {
		LearnedRank known = rank;
		if (known != null && known.isSame(name, found)) {
			rank = known.seen(Instant.now(), known.source());
			return;
		}
		LearnedRank learned = new LearnedRank(name, List.copyOf(found), Instant.now(), from);
		rank = learned;
		if (Hypixel.canStore()) RankFile.save(learned);
		else borrowed = true;
		String rankText = found.stream().map(TextPiece::text).collect(Collectors.joining());
		Dyeluxe.LOGGER.info("[Dyeluxe] Learned your rank from {}: {}", from, rankText);
	}

	static boolean isChecked() {
		return checked;
	}

	static void giveBackBorrowed() {
		if (!borrowed) return;
		borrowed = false;
		checked = false;
		rank = RankFile.load();
	}

	private static String myName() {
		return Minecraft.getInstance().getUser().getName();
	}
}
