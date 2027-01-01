package com.dyeluxe.gui.options;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class OptionSearch {
	private final List<OptionGroup> all;
	private final Component[] descriptions;
	private List<OptionGroup> found;
	private String foundFor;

	OptionSearch(List<OptionGroup> all) {
		this.all = all;
		descriptions = new Component[all.stream().mapToInt(group -> group.options().size()).sum()];
	}

	List<OptionGroup> all() {
		return all;
	}

	List<OptionGroup> matching(String typed) {
		if (descriptionsChanged() || found == null || !typed.equals(foundFor)) {
			foundFor = typed;
			found = find(cleaned(typed));
		}
		return found;
	}

	static String cleaned(String typed) {
		return typed.trim().toLowerCase(Locale.ROOT);
	}

	private boolean descriptionsChanged() {
		boolean changed = false;
		int at = 0;
		for (OptionGroup group : all) {
			for (Option option : group.options()) {
				Component now = option.description();
				if (descriptions[at] != now) changed = true;
				descriptions[at++] = now;
			}
		}
		return changed;
	}

	private List<OptionGroup> find(String search) {
		List<OptionGroup> groups = new ArrayList<>();
		for (OptionGroup group : all) {
			boolean wholeGroup = search.isEmpty() || Option.has(group.title().text(), search);
			List<Option> keep = new ArrayList<>();
			for (Option option : group.options()) {
				if (wholeGroup || option.mentions(search)) keep.add(option);
			}
			if (!keep.isEmpty()) groups.add(new OptionGroup(group.title(), group.column(), keep));
		}
		return groups;
	}
}
