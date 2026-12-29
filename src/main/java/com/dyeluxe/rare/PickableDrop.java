package com.dyeluxe.rare;

import java.util.List;

public interface PickableDrop extends RareDrop {
	DropSwitches switches();

	default boolean animated() {
		return switches().isOn(name());
	}

	static void setAnimated(List<? extends PickableDrop> drops, boolean on) {
		if (drops.isEmpty()) return;
		DropSwitches switches = drops.getFirst().switches();
		switches.set(drops.stream().map(PickableDrop::name).toList(), on);
	}
}
