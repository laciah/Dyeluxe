package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;

public interface DropPicker {
	int TITLE_HEIGHT = 16;

	default int titleHeight() {
		return TITLE_HEIGHT;
	}

	default int titleRoom(int width) {
		return width;
	}

	default boolean hasButtonAt(Pointer pointer) {
		return false;
	}

	void draw(HitBox area, double brightness, boolean canHover, boolean isCurrentPage);

	void click();

	boolean scroll(double amount);
}
