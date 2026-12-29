package com.dyeluxe.gui.popup;

import com.dyeluxe.gui.layout.Pointer;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class OpenPopup {
	private Popup current;
	private Popup closing;

	public boolean any() {
		return current != null;
	}

	public boolean is(Popup popup) {
		return current == popup;
	}

	public void open(Popup popup) {
		if (closing == popup) closing = null;
		current = popup;
	}

	public void close() {
		letGo();
		closing = current;
		current = null;
	}

	public void draw() {
		if (closing != null && !closing.drawClosing()) closing = null;
		if (current != null) current.draw();
	}

	public void click(Pointer pointer, boolean select) {
		if (current.contains(pointer)) current.click(select);
		else close();
	}

	public void letGo() {
		if (current != null) current.letGo();
	}

	public boolean scroll(double amount) {
		return current.scroll(amount);
	}

	public void keyPressed(KeyEvent event) {
		current.keyPressed(event);
	}

	public boolean charTyped(CharacterEvent event) {
		return current != null && current.charTyped(event);
	}
}
