package com.dyeluxe.skill;

import java.util.Arrays;
import java.util.List;

public enum DropGroup {
	PETS(Skill.COMBAT, "Pets"),
	DIANA(Skill.COMBAT, "Diana"),

	NETHER(Skill.FISHING, "Nether"),
	WATER(Skill.FISHING, "Water"),
	JERRY(Skill.FISHING, "Jerry"),
	SPOOKY(Skill.FISHING, "Spooky"),
	TREASURE(Skill.FISHING, "Treasure");

	private final Skill skill;
	private final String label;

	DropGroup(Skill skill, String label) {
		this.skill = skill;
		this.label = label;
	}

	public Skill skill() {
		return skill;
	}

	public String label() {
		return label;
	}

	public List<SkillDrop> drops() {
		return Arrays.stream(SkillDrop.values()).filter(drop -> drop.isIn(this)).toList();
	}
}
