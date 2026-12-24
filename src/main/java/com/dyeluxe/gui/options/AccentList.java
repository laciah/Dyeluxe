package com.dyeluxe.gui.options;

import java.util.List;
import java.util.Locale;

final class AccentList {
	private static final int ROWS = 8;
	private static final int ROWS_ABOVE_CHOSEN = 3;

	private final AccentDyes dyes;
	private List<AccentChoice> shown = List.of();
	private int marked = -1;
	private int first;

	AccentList(AccentDyes dyes) {
		this.dyes = dyes;
	}

	void showAll() {
		shown = dyes.matching("");
		marked = -1;
		first = 0;
		AccentChoice current = dyes.current();
		for (int row = 0; row < shown.size(); row++) {
			if (!shown.get(row).sameAs(current)) continue;
			marked = row;
			first = Math.max(0, Math.min(row - ROWS_ABOVE_CHOSEN, shown.size() - ROWS));
		}
	}

	void search(String typed) {
		shown = dyes.matching(typed.trim().toLowerCase(Locale.ROOT));
		marked = shown.isEmpty() ? -1 : 0;
		first = 0;
	}

	int size() {
		return shown.size();
	}

	int visibleRows() {
		return Math.min(ROWS, Math.max(1, shown.size()));
	}

	int first() {
		return first;
	}

	AccentChoice get(int index) {
		return index < shown.size() ? shown.get(index) : null;
	}

	boolean isMarked(int index) {
		return index == marked;
	}

	AccentChoice marked() {
		return shown.isEmpty() ? null : shown.get(Math.max(0, marked));
	}

	void markNext() {
		marked = Math.min(shown.size() - 1, marked + 1);
		showMarked();
	}

	void markPrevious() {
		marked = Math.max(0, marked - 1);
		showMarked();
	}

	private void showMarked() {
		if (marked < 0) return;
		if (marked < first) first = marked;
		if (marked >= first + ROWS) first = marked - (ROWS - 1);
		scrollBy(0);
	}

	void scrollBy(int rows) {
		first = Math.max(0, Math.min(first + rows, Math.max(0, shown.size() - ROWS)));
	}
}
