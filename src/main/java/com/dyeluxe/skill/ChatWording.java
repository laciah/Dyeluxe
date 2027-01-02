package com.dyeluxe.skill;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

record ChatWording(Pattern line) {
	private static final String ANY_DROP = "(?:(?:VERY |CRAZY )?RARE|INSANE|PET) DROP!";
	private static final String DROP_TITLE = "^(?<title>" + ANY_DROP + ") ";
	private static final String DUG_TITLE = "^(?<title>" + ANY_DROP + "|(?i:WOW)!) ";
	private static final String CATCH_TITLE = "^(?:[^\\w\\s]{1,3} )?(?<title>(?:GOOD|GREAT|OUTSTANDING) CATCH!) ";
	private static final String MAGIC_FIND_OR_NOTHING = "(?: \\([^()]+\\))*$";
	private static final String AMOUNT_OR_NOTHING = "(?: x\\d+)?";
	static final String RARITY = "(?:(?:COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC|(?:VERY )?SPECIAL) )?";
	private static final String LEVEL = "(?:\\[Lvl \\d+\\] )?";

	private static ChatWording endingInMagicFind(String item) {
		return new ChatWording(Pattern.compile(DROP_TITLE + item + MAGIC_FIND_OR_NOTHING));
	}

	static ChatWording item(String name) {
		return endingInMagicFind(name.replace("'", "['\u2019]"));
	}

	static ChatWording book(String enchantment, String romanLevel, int level) {
		return endingInMagicFind("Enchanted Book \\(" + enchantment + " (?:" + romanLevel + "|" + level + ")\\)");
	}

	static ChatWording pet(String name) {
		return endingInMagicFind(RARITY + LEVEL + name + "(?: Pet)?");
	}

	static ChatWording dugOut(String name) {
		return new ChatWording(Pattern.compile(DUG_TITLE + "You (?:just )?dug out (?:an? )?" + name + "!$"));
	}

	static ChatWording caught(String name) {
		return new ChatWording(Pattern.compile(CATCH_TITLE + "You caught (?:an? )*" + name + AMOUNT_OR_NOTHING + "!$"));
	}

	String titleIn(String text) {
		Matcher found = line.matcher(text);
		return found.find() ? found.group("title") : null;
	}
}
