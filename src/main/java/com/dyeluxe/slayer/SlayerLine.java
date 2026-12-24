package com.dyeluxe.slayer;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.chat.TextPiece;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SlayerLine {
	private static final String TITLE = "(?<title>(?:(?:VERY |CRAZY )?RARE|INSANE) DROP!)";
	private static final String MAGIC_FIND = "(?:\\s+\\(\\+[^()]*Magic Find\\))?";
	private static final int RED = 0xFF5555;
	private static final int PINK = 0xFF55FF;
	private static final int PURPLE = 0xAA00AA;
	private static final int AQUA = 0x55FFFF;
	private static final Pattern DROP = Pattern.compile(TITLE + "\\s+\\(?(?<item>.+?)\\)?" + MAGIC_FIND);
	private static final Pattern HELMET = Pattern.compile(
			"(?:JACKPOT! You just (?<doubled>DOUBLED)|WOMP WOMP! You just DELETED) an? (?<item>.+?)(?: x[\\d,]+)?!");
	private static final Pattern BOOK = Pattern.compile("Enchanted Book \\((.+)\\)");
	private static final Pattern RUNE = Pattern.compile("(.+ Rune) [IVX]+");
	private static final Pattern GAPS = Pattern.compile("[ \\t]+");
	private static final Pattern BEFORE_NAME = Pattern.compile("^(?:\\d+x\\s+)?[^A-Za-z0-9]*");

	private final Component message;
	private final String text;

	public SlayerLine(Component message) {
		this.message = message;
		String plain = ChatText.plain(message);
		text = ChatText.tooLong(plain) ? "" : GAPS.matcher(plain.strip()).replaceAll(" ");
	}

	public SlayerDrop drop() {
		Matcher line = DROP.matcher(text);
		return line.matches() ? named(line.group("item")) : null;
	}

	SlayerHelmetResult helmetResult() {
		Matcher line = HELMET.matcher(text);
		if (!line.matches()) return null;
		SlayerDrop drop = named(line.group("item"));
		return drop == null ? null : new SlayerHelmetResult(drop, line.group("doubled") != null);
	}

	private SlayerDrop named(String name) {
		String item = BEFORE_NAME.matcher(name.replace('\u2019', '\'')).replaceFirst("").strip();
		Matcher book = BOOK.matcher(item);
		if (book.matches()) item = book.group(1);
		Matcher rune = RUNE.matcher(item);
		if (rune.matches()) item = rune.group(1);
		if (item.startsWith(SlayerDrop.ENCHANTED_BOOK_BUNDLE_THE_ONE.label())) {
			return item.contains("The One") || goldBundle() ? SlayerDrop.ENCHANTED_BOOK_BUNDLE_THE_ONE : null;
		}
		if (item.equals("Exceedingly Rare Ender Artifact Upgrader")) return SlayerDrop.EXCEEDINGLY_RARE_ENDER_ARTIFACT_UPGRADER;
		return SlayerDrop.named(item);
	}

	private boolean goldBundle() {
		for (TextPiece piece : ChatText.styledPieces(message)) {
			if (piece.text().contains("Bundle")) return "gold".equals(piece.colour()) || "#FFAA00".equalsIgnoreCase(piece.colour());
		}
		return false;
	}

	DropTitle title() {
		Matcher line = DROP.matcher(text);
		String title = line.matches() ? line.group("title") : "RARE DROP!";
		for (TextPiece piece : ChatText.styledPieces(message)) {
			if (!piece.text().contains("DROP!") || piece.colour() == null) continue;
			var colour = TextColor.parseColor(piece.colour()).result();
			if (colour.isPresent()) return new DropTitle(title, colour.get().getValue());
		}
		return new DropTitle(title, usualColour(title));
	}

	private static int usualColour(String title) {
		if (title.startsWith("INSANE")) return RED;
		if (title.startsWith("CRAZY")) return PINK;
		return title.startsWith("VERY") ? PURPLE : AQUA;
	}
}
