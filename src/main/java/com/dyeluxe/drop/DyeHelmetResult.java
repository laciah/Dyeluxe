package com.dyeluxe.drop;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record DyeHelmetResult(String dye, boolean doubled) {
	public static final Pattern PATTERN = Pattern.compile(
			"(?:JACKPOT!|WOMP WOMP!) You just (?<what>DOUBLED|DELETED) (?:a|an) (?<dye>[A-Za-z ]+ Dye)!");

	static DyeHelmetResult read(String line) {
		Matcher matcher = PATTERN.matcher(line);
		if (!matcher.matches()) return null;
		return new DyeHelmetResult(matcher.group("dye"), matcher.group("what").equals("DOUBLED"));
	}
}
