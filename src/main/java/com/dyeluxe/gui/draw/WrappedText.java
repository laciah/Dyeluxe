package com.dyeluxe.gui.draw;

import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class WrappedText {
	private Component text;
	private int width;
	private int version;
	private int widest;
	private List<FormattedCharSequence> lines = List.of();

	public List<FormattedCharSequence> lines(Painter draw, Component newText, int newWidth) {
		int now = draw.window().version();
		if (newText != text || newWidth != width || now != version) {
			text = newText;
			width = newWidth;
			version = now;
			lines = TextWrap.wrap(draw.font(), newText, newWidth);
			widest = 0;
			for (FormattedCharSequence line : lines) widest = Math.max(widest, draw.font().width(line));
		}
		return lines;
	}

	public int widest() {
		return widest;
	}
}
