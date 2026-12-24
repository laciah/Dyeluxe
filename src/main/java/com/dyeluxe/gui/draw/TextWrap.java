package com.dyeluxe.gui.draw;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public final class TextWrap {
	private TextWrap() {}

	public static List<FormattedCharSequence> wrap(Font font, Component text, int width) {
		List<FormattedCharSequence> lines = new ArrayList<>();
		for (FormattedCharSequence line : font.split(text, width)) lines.add(lines.isEmpty() ? line : withoutLeadingSpaces(line));
		return lines;
	}

	private static FormattedCharSequence withoutLeadingSpaces(FormattedCharSequence line) {
		return sink -> {
			boolean[] leading = {true};
			return line.accept((position, style, codePoint) -> {
				if (leading[0] && codePoint == ' ') return true;
				leading[0] = false;
				return sink.accept(position, style, codePoint);
			});
		};
	}
}
