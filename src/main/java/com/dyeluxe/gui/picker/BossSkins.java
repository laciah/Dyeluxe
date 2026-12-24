package com.dyeluxe.gui.picker;

import com.dyeluxe.render.HeadItem;
import net.minecraft.world.item.component.ResolvableProfile;

final class BossSkins {
	static final ResolvableProfile REVENANT_HOOD = profile("Revenant Horror",
			"2b0aad2f4f06d2e0ca83c5462460065fc4a0d3093ab67c564a5ae5d89dbf02b4");
	static final ResolvableProfile VAMPIRE = profile("Riftstalker Bloodfiend",
			"5aa29ea961757dc3c90bfabf302c5abe9d308fb4a7d3864e5788ad2cc9160aa2");

	private BossSkins() {}

	private static ResolvableProfile profile(String name, String skin) {
		return ResolvableProfile.createResolved(HeadItem.profile(name, skin));
	}
}
