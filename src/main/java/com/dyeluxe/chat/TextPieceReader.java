package com.dyeluxe.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class TextPieceReader implements FormattedText.StyledContentConsumer<Void> {
	private final List<TextPiece> pieces = new ArrayList<>();
	private final StringBuilder current = new StringBuilder();

	List<TextPiece> pieces() {
		return pieces;
	}

	@Override
	public Optional<Void> accept(Style base, String text) {
		Style style = base;
		for (int index = 0; index < text.length(); index++) {
			char letter = text.charAt(index);
			if (letter != '§' || index + 1 == text.length()) {
				current.append(letter);
				continue;
			}
			ChatFormatting format = ChatFormatting.getByCode(Character.toLowerCase(text.charAt(++index)));
			if (format == null) continue;
			endPiece(style);
			style = format == ChatFormatting.RESET ? base : style.applyLegacyFormat(format);
		}
		endPiece(style);
		return Optional.empty();
	}

	private void endPiece(Style style) {
		if (current.isEmpty()) return;
		TextColor colour = style.getColor();
		pieces.add(new TextPiece(current.toString(), colour == null ? null : colour.serialize(), style.isBold()));
		current.setLength(0);
	}
}
