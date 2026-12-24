package com.dyeluxe.drop;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record Purchase(String dye, boolean auctioned) {
	private static final Set<String> AUCTIONED = Set.of("Dark Purple Dye");

	private static final Pattern PATTERN = Pattern.compile(
			"You (?<verb>bought|claimed) (?<dye>[A-Za-z ]+ Dye)(?: x[\\d,]+)?(?: for [^!]+)?!");

	static Purchase read(String line) {
		Matcher matcher = PATTERN.matcher(line);
		if (!matcher.matches()) return null;
		String dye = matcher.group("dye");
		boolean claimed = matcher.group("verb").equals("claimed");
		boolean known = claimed ? AUCTIONED.contains(dye) : ShopPrice.BY_DYE.containsKey(dye);
		return known ? new Purchase(dye, claimed) : null;
	}
}
