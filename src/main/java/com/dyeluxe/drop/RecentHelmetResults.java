package com.dyeluxe.drop;

import com.dyeluxe.totem.PopMode;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

final class RecentHelmetResults {
	private static final long REMEMBERED_FOR = TimeUnit.SECONDS.toNanos(1);

	private record Remembered(boolean doubled, long at) {}

	private final Map<String, Remembered> byDye = new HashMap<>();

	void remember(DyeHelmetResult result) {
		byDye.put(result.dye(), new Remembered(result.doubled(), System.nanoTime()));
	}

	PopMode take(String dye) {
		long now = System.nanoTime();
		byDye.values().removeIf(result -> now - result.at() > REMEMBERED_FOR);
		Remembered result = byDye.remove(dye);
		if (result == null) return PopMode.NONE;
		return result.doubled() ? PopMode.DOUBLED : PopMode.DELETED;
	}
}
