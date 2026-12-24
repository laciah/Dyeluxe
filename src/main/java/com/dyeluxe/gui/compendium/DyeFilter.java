package com.dyeluxe.gui.compendium;

import java.util.Objects;

final class DyeFilter {
	private static String source;
	private static boolean obtainedOnly;

	String source() {
		return source;
	}

	boolean isSource(String name) {
		return name.equals(source);
	}

	void toggleSource(String name) {
		source = isSource(name) ? null : name;
	}

	boolean obtainedOnly() {
		return obtainedOnly;
	}

	void toggleObtained() {
		obtainedOnly = !obtainedOnly;
	}

	boolean active() {
		return obtainedOnly || source != null;
	}

	boolean same(String otherSource, boolean otherObtained) {
		return obtainedOnly == otherObtained && Objects.equals(source, otherSource);
	}
}
