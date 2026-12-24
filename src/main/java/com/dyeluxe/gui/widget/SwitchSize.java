package com.dyeluxe.gui.widget;

public record SwitchSize(int width, int height, int padding) {
	public static final SwitchSize NORMAL = new SwitchSize(26, 14, 2);
	public static final SwitchSize SMALL = new SwitchSize(21, 11, 2);

	int knob() {
		return height - 2 * padding;
	}

	int travel() {
		return width - 2 * padding - knob();
	}
}
