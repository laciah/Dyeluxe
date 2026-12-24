package com.dyeluxe.gui.options;

import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.gui.draw.Label;

import java.util.Locale;
import java.util.Objects;

record AccentChoice(String name, int rgb, Label label, String searchName) {
	static final AccentChoice RANDOM = new AccentChoice(null, 0, new Label("Random"), "random");

	static AccentChoice dye(String name, int rgb) {
		String shortName = DyeLooks.shortName(name);
		return new AccentChoice(name, rgb, new Label(shortName), shortName.toLowerCase(Locale.ROOT));
	}

	boolean random() {
		return name == null;
	}

	boolean sameAs(AccentChoice other) {
		return Objects.equals(name, other.name);
	}
}
