package com.dyeluxe.gui.options;

import com.dyeluxe.config.Settings;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.dye.Dyes;
import com.dyeluxe.gui.draw.Accent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AccentDyes {
	private final Accent accent;
	private final List<AccentChoice> all = Dyes.counted().stream().map(dye -> AccentChoice.dye(dye, DyeLooks.hexOf(dye))).toList();

	public AccentDyes(Accent accent) {
		this.accent = accent;
	}

	public void apply() {
		AccentChoice chosen = current();
		if (chosen.random()) chosen = all.get(ThreadLocalRandom.current().nextInt(all.size()));
		accent.use(chosen.rgb());
	}

	void pick(AccentChoice choice) {
		Settings.setAccentDye(choice.random() ? "" : choice.name());
		apply();
	}

	AccentChoice current() {
		String chosen = Settings.accentDye();
		for (AccentChoice choice : all) {
			if (choice.name().equals(chosen)) return choice;
		}
		return AccentChoice.RANDOM;
	}

	List<AccentChoice> matching(String search) {
		List<AccentChoice> found = new ArrayList<>();
		if (AccentChoice.RANDOM.searchName().contains(search)) found.add(AccentChoice.RANDOM);
		for (AccentChoice choice : all) {
			if (choice.searchName().contains(search)) found.add(choice);
		}
		return found;
	}
}
