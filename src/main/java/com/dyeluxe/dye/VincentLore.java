package com.dyeluxe.dye;

import com.dyeluxe.chat.ChatText;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class VincentLore {
	static final int NO_COUNT = -1;
	private static final int ZEROS_IN_THOUSAND = 3;
	private static final int ZEROS_IN_MILLION = 6;
	private static final int ZEROS_IN_BILLION = 9;
	private static final String GREEN = "{55FF55}";
	private static final String GREY = "{AAAAAA}";
	private static final String DARK_GREY = "{555555}";

	private static final Pattern COUNT = Pattern.compile("You['\u2019]ve (?:dropped|bought): (?<count>[\\d,]+)");
	private static final Pattern HIDDEN = Pattern.compile("^(?:Hex #|Global |You['\u2019]ve |(?:Right-|Left-)?[Cc]lick to )");
	private static final Pattern BOOST_NOTE = Pattern.compile("^This dye is [\\d.,]+x as common during");
	private static final Pattern BOOSTED_ODDS = Pattern.compile("^\\s*1/([\\d.,]+)([kKmMbB]?)\\s+1/[\\d.,]+[kKmMbB]?(?=\\s)");
	private static final Pattern CHANCE = Pattern.compile("% chance$");

	private static final BigDecimal ONE_HUNDRED = new BigDecimal(100);
	private static final MathContext THREE_DIGITS = new MathContext(3, RoundingMode.HALF_UP);

	private final List<String> lines = new ArrayList<>();
	private boolean inBoostNote;
	private String normalChance;

	private VincentLore() {}

	static int count(List<Component> lore) {
		for (Component line : lore) {
			Matcher count = COUNT.matcher(ChatText.plain(line));
			if (!count.find()) continue;
			try {
				return Integer.parseInt(count.group("count").replace(",", ""));
			} catch (NumberFormatException error) {
				return NO_COUNT;
			}
		}
		return NO_COUNT;
	}

	static boolean isCollapsed(List<Component> lore) {
		for (Component line : lore) {
			String words = ChatText.plain(line).strip();
			if (words.startsWith("Click to ") && !words.contains("collapse")) return true;
		}
		return false;
	}

	static String sources(List<Component> lore) {
		VincentLore reader = new VincentLore();
		for (Component line : lore) reader.add(line);
		return joined(reader.lines);
	}

	static String withoutHidden(String markup) {
		List<String> kept = new ArrayList<>();
		for (String line : markup.split("\n")) {
			if (!HIDDEN.matcher(SourceMarkup.plain(line)).find()) kept.add(line);
		}
		return String.join("\n", kept).stripTrailing();
	}

	private void add(Component line) {
		String plain = ChatText.plain(line);
		String words = plain.strip();
		if (words.isEmpty()) {
			endParagraph();
			return;
		}
		if (BOOST_NOTE.matcher(words).find()) inBoostNote = true;
		if (inBoostNote || HIDDEN.matcher(words).find()) return;
		if (normalChance != null && CHANCE.matcher(words).find()) {
			lines.add(DARK_GREY + normalChance + "% chance");
			return;
		}
		Matcher boosted = BOOSTED_ODDS.matcher(plain);
		if (boosted.find()) {
			normalChance = percent(boosted.group(1), boosted.group(2));
			String normalOdds = GREEN + "1" + GREY + "/" + GREEN + boosted.group(1) + boosted.group(2);
			lines.add(normalOdds + SourceMarkup.write(line, boosted.end()));
		} else {
			lines.add(SourceMarkup.write(line, 0));
		}
	}

	private void endParagraph() {
		inBoostNote = false;
		if (!lines.isEmpty() && !lines.getLast().isEmpty()) lines.add("");
	}

	private static String joined(List<String> lines) {
		while (!lines.isEmpty() && lines.getLast().isEmpty()) lines.removeLast();
		return String.join("\n", lines);
	}

	private static String percent(String number, String unit) {
		try {
			BigDecimal odds = new BigDecimal(number.replace(",", "")).movePointRight(zerosIn(unit));
			if (odds.signum() <= 0) return null;
			return ONE_HUNDRED.divide(odds, THREE_DIGITS).stripTrailingZeros().toPlainString();
		} catch (NumberFormatException error) {
			return null;
		}
	}

	private static int zerosIn(String unit) {
		return switch (unit.toLowerCase(Locale.ROOT)) {
			case "k" -> ZEROS_IN_THOUSAND;
			case "m" -> ZEROS_IN_MILLION;
			case "b" -> ZEROS_IN_BILLION;
			default -> 0;
		};
	}
}
