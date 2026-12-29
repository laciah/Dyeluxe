package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.ItemIcon;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.motion.HoverGlow;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.rare.PickableDrop;
import net.minecraft.network.chat.Component;

final class DropRow {
	final PickableDrop drop;
	final Label name;
	final ItemIcon icon;
	final HoverGlow glow = new HoverGlow();
	final SwitchMotion motion = new SwitchMotion();

	DropRow(PickableDrop drop) {
		this.drop = drop;
		name = new Label(Component.literal(drop.shortLabel()).withStyle(drop.colour()));
		icon = new ItemIcon(drop.stack());
	}
}
