package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.motion.FrameClock;

import java.util.HashMap;
import java.util.Map;

final class HeadSpins {
	private static final double LONGEST_STEP = 0.05;

	private final FrameClock clock;
	private final Map<String, HeadSpin> spins = new HashMap<>();

	HeadSpins(FrameClock clock) {
		this.clock = clock;
	}

	void stopAll() {
		spins.clear();
	}

	HeadSpin step(String dye, boolean over) {
		HeadSpin spin = spins.get(dye);
		double seconds = Math.min(LONGEST_STEP, clock.seconds());
		if (over) {
			if (spin == null) spins.put(dye, spin = new HeadSpin());
			spin.hover(seconds);
			return spin;
		}
		if (spin == null) return null;
		if (spin.turnBack(seconds)) return spin;
		spins.remove(dye);
		return null;
	}
}
