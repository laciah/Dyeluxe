package com.dyeluxe.gui.draw;

import net.minecraft.network.chat.Component;

public final class Label {
	private static final String DOTS = "...";

	private final Component text;
	private int width;
	private int measuredFor;
	private Label shortened;
	private int shortenedTo;
	private int shortenedFor;

	public Label(Component text) {
		this.text = text;
	}

	public Label(String text) {
		this(Component.literal(text));
	}

	public Component text() {
		return text;
	}

	int width(Painter draw) {
		int version = draw.window().version();
		if (measuredFor != version) {
			measuredFor = version;
			width = draw.width(text);
		}
		return width;
	}

	public Label fitted(Painter draw, int room) {
		if (width(draw) <= room) return this;
		if (shortened == null || shortenedTo != room || shortenedFor != measuredFor) {
			shortened = shortened(draw, room);
			shortenedTo = room;
			shortenedFor = measuredFor;
		}
		return shortened;
	}

	private Label shortened(Painter draw, int room) {
		String left = text.getString();
		while (!left.isEmpty() && draw.width(left + DOTS) > room) left = left.substring(0, left.length() - 1);
		return new Label(left + DOTS);
	}
}
