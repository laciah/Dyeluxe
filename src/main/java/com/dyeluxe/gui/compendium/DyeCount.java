package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.Dyes;
import com.dyeluxe.gui.draw.Label;

record DyeCount(int amount, Label text) {
	static final DyeCount UNKNOWN = of(-1);
	private static final Label BOUGHT = new Label("You've bought: ");
	private static final Label DROPPED = new Label("You've dropped: ");

	static DyeCount of(int amount) {
		return new DyeCount(amount, new Label(String.valueOf(amount)));
	}

	boolean known() {
		return amount >= 0;
	}

	boolean none() {
		return amount == 0;
	}

	boolean some() {
		return amount > 0;
	}

	static Label caption(DyeEntry dye) {
		return Dyes.bought(dye.name()) ? BOUGHT : DROPPED;
	}
}
