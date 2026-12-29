package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.layout.HitBox;

public interface DropPicker {
	void draw(HitBox area, boolean canHover, boolean isCurrentPage);

	void click();

	boolean scroll(double amount);
}
