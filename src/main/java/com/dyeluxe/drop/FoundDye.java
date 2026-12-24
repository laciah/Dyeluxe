package com.dyeluxe.drop;

import com.dyeluxe.dye.Dyes;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record FoundDye(String player, String dye, boolean lootshared) {
	public static final Pattern PATTERN = Pattern.compile(
			"(?:SUPER )?WOW! (?:\\[[^\\]]+] )?(?<player>[A-Za-z0-9_]+) (?:found|lootshared) (?:a|an) (?<dye>[A-Za-z ]+ Dye)(?: #[\\d,]+)?!");

	static FoundDye read(String line) {
		Matcher find = PATTERN.matcher(line);
		if (!find.matches() || Dyes.displayOnly(find.group("dye"))) return null;
		return new FoundDye(find.group("player"), find.group("dye"), line.startsWith("SUPER WOW!"));
	}
}
