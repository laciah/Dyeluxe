package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Label;

import java.util.List;

public record OptionGroup(Label title, int column, List<Option> options) {
	public static final int LEFT = 0;
	public static final int RIGHT = 1;

	public OptionGroup(String title, int column, Option... options) {
		this(new Label(title), column, List.of(options));
	}
}
