package com.dyeluxe.gui.page;

import com.dyeluxe.gui.widget.SearchField;

public interface MenuPage {
	void draw(boolean isCurrentPage);

	void drawOverlay(boolean canHover);

	boolean click(boolean settled);

	boolean scroll(double amount);

	SearchField search();

	default boolean back() {
		return false;
	}

	default boolean warns() {
		return false;
	}

	default void leave() {}
}
