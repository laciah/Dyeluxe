package com.dyeluxe.dye;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.chat.TextPiece;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.regex.Pattern;

final class SourceMarkup {
	private static final int GREY = 0xAAAAAA;
	private static final int RGB_ONLY = 0xFFFFFF;
	private static final int HEX = 16;
	private static final String BOLD = "*";
	private static final Pattern TAG = Pattern.compile("\\{[0-9A-F]*\\*?\\}");

	private SourceMarkup() {}

	static String plain(String markup) {
		return TAG.matcher(markup).replaceAll("").strip();
	}

	static String write(Component line, int lettersToSkip) {
		StringBuilder markup = new StringBuilder();
		int stillToSkip = lettersToSkip;
		for (TextPiece piece : ChatText.styledPieces(line)) {
			String text = piece.text();
			int skipped = Math.min(stillToSkip, text.length());
			stillToSkip -= skipped;
			if (skipped < text.length()) markup.append(tag(piece)).append(withoutBrackets(text.substring(skipped)));
		}
		return markup.toString();
	}

	private static String tag(TextPiece piece) {
		return String.format("{%06X%s}", rgb(piece) & RGB_ONLY, piece.bold() ? BOLD : "");
	}

	private static String withoutBrackets(String text) {
		return text.replace('{', '(').replace('}', ')');
	}

	private static int rgb(TextPiece piece) {
		if (piece.colour() == null) return GREY;
		return TextColor.parseColor(piece.colour()).result().map(TextColor::getValue).orElse(GREY);
	}

	static Component read(String markup) {
		MutableComponent line = Component.empty();
		Style style = style("");
		int position = 0;
		while (position < markup.length()) {
			int tagStart = markup.indexOf('{', position);
			int textEnd = tagStart < 0 ? markup.length() : tagStart;
			if (textEnd > position) line.append(Component.literal(markup.substring(position, textEnd)).withStyle(style));
			if (tagStart < 0) break;
			int tagEnd = markup.indexOf('}', tagStart);
			if (tagEnd < 0) break;
			style = style(markup.substring(tagStart + 1, tagEnd));
			position = tagEnd + 1;
		}
		return line;
	}

	private static Style style(String tag) {
		boolean bold = tag.endsWith(BOLD);
		String hex = bold ? tag.substring(0, tag.length() - BOLD.length()) : tag;
		return Style.EMPTY.withColor(TextColor.fromRgb(colour(hex))).withBold(bold);
	}

	private static int colour(String hex) {
		try {
			return hex.isEmpty() ? GREY : Integer.parseInt(hex, HEX);
		} catch (NumberFormatException error) {
			return GREY;
		}
	}
}
