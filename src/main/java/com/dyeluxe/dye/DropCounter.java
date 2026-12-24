package com.dyeluxe.dye;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

final class DropCounter {
	private static final long SAME_DROP_WITHIN = TimeUnit.SECONDS.toNanos(2);

	private record HelmetResult(boolean doubled, long at) {}

	private final Map<String, Long> dropsWithoutResult = new HashMap<>();
	private final Map<String, HelmetResult> resultsWithoutDrop = new HashMap<>();

	int gainFromDrop(String dye, long now) {
		forgetOld(now);
		HelmetResult result = resultsWithoutDrop.remove(dye);
		if (result != null) return result.doubled() ? 2 : 0;
		dropsWithoutResult.put(dye, now);
		return 1;
	}

	int gainFromHelmet(String dye, boolean doubled, long now) {
		forgetOld(now);
		boolean dropAlreadyCounted = dropsWithoutResult.remove(dye) != null;
		if (dropAlreadyCounted) return doubled ? 1 : -1;
		resultsWithoutDrop.put(dye, new HelmetResult(doubled, now));
		return 0;
	}

	private void forgetOld(long now) {
		dropsWithoutResult.values().removeIf(droppedAt -> now - droppedAt > SAME_DROP_WITHIN);
		resultsWithoutDrop.values().removeIf(result -> now - result.at() > SAME_DROP_WITHIN);
	}
}
