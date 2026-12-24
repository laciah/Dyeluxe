package com.dyeluxe.hypixel;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.chat.TextPiece;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class RankText {
	private static final String RANK_TAG = "\\[(?:[A-Z+]+|\\u12DE)] ";
	private static final String NAME_END = "(?![A-Za-z0-9_])";

	private RankText() {}

	static List<TextPiece> find(Component message, String name) {
		List<TextPiece> pieces = ChatText.styledPieces(message);
		StringBuilder full = new StringBuilder();
		for (TextPiece piece : pieces) full.append(piece.text());

		Matcher rank = Pattern.compile(RANK_TAG + Pattern.quote(name) + NAME_END).matcher(full);
		return rank.find() ? merge(slice(pieces, rank.start(), rank.end())) : null;
	}

	static List<TextPiece> merge(List<TextPiece> pieces) {
		List<TextPiece> merged = new ArrayList<>();
		for (TextPiece piece : pieces) {
			TextPiece last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
			if (last != null && Objects.equals(last.colour(), piece.colour()) && last.bold() == piece.bold()) {
				merged.set(merged.size() - 1, new TextPiece(last.text() + piece.text(), last.colour(), last.bold()));
			} else {
				merged.add(piece);
			}
		}
		return merged;
	}

	private static List<TextPiece> slice(List<TextPiece> pieces, int start, int end) {
		List<TextPiece> sliced = new ArrayList<>();
		int position = 0;
		for (TextPiece piece : pieces) {
			int from = Math.max(start, position);
			int to = Math.min(end, position + piece.text().length());
			if (from < to) {
				String text = piece.text().substring(from - position, to - position);
				sliced.add(new TextPiece(text, piece.colour(), piece.bold()));
			}
			position += piece.text().length();
		}
		return sliced;
	}
}
