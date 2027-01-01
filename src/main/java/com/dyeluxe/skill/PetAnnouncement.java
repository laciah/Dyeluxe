package com.dyeluxe.skill;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

record PetAnnouncement(String player, String pet) {
	private static final Pattern LINE = Pattern.compile("WOW! (?:\\[[^\\[\\]]+\\] )?(?<player>\\w{1,16}) found an? "
			+ ChatWording.RARITY + "(?<pet>[A-Za-z -]+) pet!", Pattern.CASE_INSENSITIVE);

	static PetAnnouncement read(String text) {
		Matcher line = LINE.matcher(text);
		return line.matches() ? new PetAnnouncement(line.group("player"), line.group("pet")) : null;
	}
}
