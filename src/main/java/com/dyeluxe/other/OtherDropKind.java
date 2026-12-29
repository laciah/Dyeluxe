package com.dyeluxe.other;

import java.util.Arrays;
import java.util.List;

public enum OtherDropKind {
	FISHING("Fishing"),
	DIANA("Diana");

	private final String label;

	OtherDropKind(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public List<OtherDrop> drops() {
		return Arrays.stream(OtherDrop.values()).filter(drop -> drop.kind() == this).toList();
	}
}
