package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.layout.HitBox;
import net.minecraft.network.chat.Component;

final class ButtonOption extends Option {
	final Label button;
	final Runnable press;
	final HitBox row = new HitBox();

	ButtonOption(String name, String description, String button, Runnable press) {
		this(name, Component.literal(description), button, press);
	}

	private ButtonOption(String name, Component description, String button, Runnable press) {
		super(name, () -> description);
		this.button = new Label(button);
		this.press = press;
	}
}
