package com.dyeluxe.dungeon.drop;

import com.dyeluxe.rare.ChestFind;
import com.dyeluxe.rare.RareDropLine;
import net.minecraft.network.chat.Component;

import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MobDrops {
	private static final long PICK_UP_FOLLOWS_FOR = TimeUnit.MINUTES.toNanos(1);
	private static final Pattern PICKED_UP = Pattern.compile("(?:\\[[^\\[\\]]{1,12}\\] )?(?<player>\\w{1,16}) has obtained (?<item>.+)!");

	private boolean pickUpFollows;
	private long droppedAt;

	ChestFind<DungeonDrop> read(Component message, String line, String myName, long now) {
		String text = line.strip();
		RareDropLine rareDrop = RareDropLine.read(text);
		if (rareDrop != null) {
			DungeonDrop drop = DungeonDrop.named(rareDrop.item());
			if (drop == null || !drop.fromMobs()) return null;
			pickUpFollows = true;
			droppedAt = now;
			return new ChestFind<>(drop, rareDrop.titleIn(message));
		}
		Matcher pickedUp = PICKED_UP.matcher(text);
		if (!pickedUp.matches() || !pickedUp.group("player").equals(myName)) return null;
		DungeonDrop drop = DungeonDrop.mobDropAtEndOf(pickedUp.group("item"));
		if (drop == null) return null;
		boolean alreadyPlayed = pickUpFollows && now - droppedAt <= PICK_UP_FOLLOWS_FOR;
		pickUpFollows = false;
		return alreadyPlayed ? null : new ChestFind<>(drop, null);
	}
}
