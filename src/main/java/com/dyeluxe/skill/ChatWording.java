package com.dyeluxe.skill;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

record ChatWording(Pattern line) {
	private static final String TITLE = "^(?<title>(?:(?:VERY |CRAZY )?RARE|INSANE|PET) DROP!) ";
	private static final String MAGIC_FIND_OR_NOTHING = "(?: \\([^()]+\\))*$";
	static final String RARITY = "(?:(?:COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC|(?:VERY )?SPECIAL) )?";
	private static final String LEVEL = "(?:\\[Lvl \\d+\\] )?";

	private static ChatWording endingInMagicFind(String item) {
		return new ChatWording(Pattern.compile(TITLE + item + MAGIC_FIND_OR_NOTHING));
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
		return new ChatWording(Pattern.compile(TITLE + "You dug out an? " + name + "!$"));
	}

	String titleIn(String text) {
		Matcher found = line.matcher(text);
		return found.find() ? found.group("title") : null;
	}
}
