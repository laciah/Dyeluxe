package com.dyeluxe.badge;

final class ViewedBadge {
	private static final int TICKS_KEPT = 20;

	private Badge badge;
	private int seenAt;

	void saw(Badge shown, int tick) {
		badge = shown;
		seenAt = tick;
	}

	Badge at(int tick) {
		if (tick - seenAt > TICKS_KEPT) badge = null;
		return badge;
	}
}
