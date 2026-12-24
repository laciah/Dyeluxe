package com.dyeluxe.gui.options;

import com.dyeluxe.gui.layout.HitBox;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

final class DropdownOption extends Option {
	final Dropdown dropdown;
	final HitBox row = new HitBox();

	DropdownOption(String name, Supplier<Component> hint, Dropdown dropdown) {
		super(name, hint);
		this.dropdown = dropdown;
	}
}
