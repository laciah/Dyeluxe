package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.motion.HoverGlow;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.slayer.SlayerDrop;
import net.minecraft.network.chat.Component;

final class DropRow {
	final SlayerDrop drop;
	final Label name;
	final DropIcon icon;
	final HoverGlow glow = new HoverGlow();
	final SwitchMotion motion = new SwitchMotion();

	DropRow(SlayerDrop drop) {
		this.drop = drop;
		name = new Label(Component.literal(drop.shortLabel()).withStyle(drop.colour()));
		icon = new DropIcon(drop);
	}
}
