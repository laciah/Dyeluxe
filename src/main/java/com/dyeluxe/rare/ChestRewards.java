package com.dyeluxe.rare;

import net.minecraft.network.chat.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChestRewards<Kind extends RareDrop> {
	private static final long LIST_FOLLOWS_FOR = TimeUnit.SECONDS.toNanos(1);
	private static final String INDENT = "  ";
	private static final Pattern REWARD = Pattern.compile("(?<rare>RARE REWARD! )?(?<item>.+?)(?: x\\d+)?");
	private static final Pattern ANNOUNCEMENT = Pattern.compile("RNG DROP! (?:\\[[^\\[\\]]{1,12}\\] )?\\w{1,16} just found an? (?<item>.+)!");
	private static final String RARE_TITLE = "RARE REWARD!";
	private static final int GOLD = 0xFFAA00;
	private static final String ANNOUNCED_TITLE = "RNG DROP!";
	private static final int PINK = 0xFF55FF;

	private final Pattern heading;
	private final Function<String, Kind> dropNamed;
	private boolean listFollows;
	private long headingAt;
	private ChestFind<Kind> announced;
	private long announcedAt;

	public ChestRewards(String chestKinds, Function<String, Kind> dropNamed) {
		heading = Pattern.compile("(?:" + chestKinds + ") CHEST REWARDS");
		this.dropNamed = dropNamed;
	}

	public ChestFind<Kind> read(Component message, String line, long now) {
		String text = line.strip();
		if (heading.matcher(text).matches()) {
			listFollows = true;
			headingAt = now;
			return null;
		}
		Matcher announcement = ANNOUNCEMENT.matcher(text);
		if (announcement.matches()) {
			announced = find(announcement, DropTitle.colouredLike(message, ANNOUNCED_TITLE, ANNOUNCED_TITLE, PINK));
			announcedAt = now;
			return null;
		}
		if (listFollows && now - headingAt > LIST_FOLLOWS_FOR) listFollows = false;
		Matcher reward = REWARD.matcher(text);
		if (!listFollows || !line.startsWith(INDENT) || !reward.matches()) return null;
		boolean rare = reward.group("rare") != null;
		ChestFind<Kind> find = find(reward, rare ? DropTitle.colouredLike(message, RARE_TITLE, RARE_TITLE, GOLD) : null);
		return isAnnounced(find, now) ? announced : find;
	}

	private boolean isAnnounced(ChestFind<Kind> find, long now) {
		return find != null && announced != null && find.drop() == announced.drop() && now - announcedAt <= LIST_FOLLOWS_FOR;
	}

	private ChestFind<Kind> find(Matcher line, DropTitle title) {
		Kind drop = dropNamed.apply(DropText.itemName(line.group("item")));
		return drop == null ? null : new ChestFind<>(drop, title);
	}
}
