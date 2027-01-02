package com.dyeluxe.skill;

import com.dyeluxe.config.Settings;
import com.dyeluxe.config.SkillSettings;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum Skill {
	COMBAT(Settings.COMBAT),
	FISHING(Settings.FISHING);

	private final SkillSettings settings;

	Skill(SkillSettings settings) {
		this.settings = settings;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public SkillSettings settings() {
		return settings;
	}

	public List<DropGroup> groups() {
		return Arrays.stream(DropGroup.values()).filter(group -> group.skill() == this).toList();
	}

	public List<SkillDrop> drops() {
		return Arrays.stream(SkillDrop.values()).filter(drop -> drop.skill() == this).toList();
	}
}
