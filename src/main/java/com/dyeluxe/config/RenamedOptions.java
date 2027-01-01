package com.dyeluxe.config;

import java.util.List;
import java.util.Map;
import java.util.Properties;

final class RenamedOptions {
	private static final Map<String, List<String>> NEW_NAMES = Map.of(
			"otherDrops", List.of("fishingDrops", "combatDrops"),
			"otherNames", List.of("fishingNames", "combatNames"),
			"otherHelmet", List.of("fishingHelmet", "combatHelmet"),
			"hideOtherMessage", List.of("fishingHideMessage", "combatHideMessage"),
			"otherDropsOff", List.of("skillDropsOff"));

	private RenamedOptions() {}

	static boolean rename(Properties saved) {
		boolean renamed = false;
		for (Map.Entry<String, List<String>> option : NEW_NAMES.entrySet()) {
			Object choice = saved.remove(option.getKey());
			if (choice == null) continue;
			for (String newName : option.getValue()) saved.putIfAbsent(newName, choice);
			renamed = true;
		}
		return renamed;
	}
}
