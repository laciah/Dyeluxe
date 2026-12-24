package com.dyeluxe.pirate.texture;

record Span(int first, int last) {
	private static final int PADDING = 2;

	int length() {
		return last - first + 1;
	}

	Span padded(int size) {
		return new Span(Math.max(0, first - PADDING), Math.min(size - 1, last + PADDING));
	}

	Span evened(int size) {
		if (length() % 2 == 0) return this;
		if (last < size - 1) return new Span(first, last + 1);
		return first > 0 ? new Span(first - 1, last) : this;
	}
}
