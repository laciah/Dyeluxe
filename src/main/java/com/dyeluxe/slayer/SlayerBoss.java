package com.dyeluxe.slayer;

import java.util.Arrays;
import java.util.List;

public enum SlayerBoss {
	REVENANT("Revenant Horror"),
	TARANTULA("Tarantula Broodfather"),
	SVEN("Sven Packmaster"),
	VOIDGLOOM("Voidgloom Seraph"),
	INFERNO("Inferno Demonlord"),
	RIFTSTALKER("Riftstalker Bloodfiend");

	private final String label;

	SlayerBoss(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public List<SlayerDrop> drops() {
		return Arrays.stream(SlayerDrop.values()).filter(drop -> drop.comesFrom(this)).toList();
	}
}
