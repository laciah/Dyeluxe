package com.dyeluxe.gui.popup;

import com.dyeluxe.gui.layout.Pointer;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public interface Popup {
	void draw();

	boolean contains(Pointer pointer);

	void click(boolean select);

	boolean scroll(double amount);

	void keyPressed(KeyEvent event);

	default void letGo() {}

	default boolean drawClosing() {
		return false;
	}

	default boolean charTyped(CharacterEvent event) {
		return false;
	}
}
