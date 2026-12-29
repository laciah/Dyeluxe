package com.dyeluxe.gui.page;

import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.widget.SearchField;

public final class ComingSoonPage implements MenuPage {
	private final Painter draw;
	private final OpeningAnimation opening;
	private final Label text = new Label("Coming soon");

	public ComingSoonPage(Painter draw, OpeningAnimation opening) {
		this.draw = draw;
		this.opening = opening;
	}

	@Override
	public void draw(boolean isCurrentPage) {
		if (!draw.beginSlideIn(opening.page())) return;
		WindowLayout window = draw.window();
		int left = (window.sidebarRight() + window.right() - draw.width(text)) / 2;
		int top = (window.sidebarTop() + window.bottom() - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(text, left, top, Palette.TAB_TEXT, true);
		draw.endSlideIn();
	}

	@Override
	public void drawOverlay(boolean canHover) {}

	@Override
	public boolean click(boolean settled) {
		return false;
	}

	@Override
	public boolean scroll(double amount) {
		return false;
	}

	@Override
	public SearchField search() {
		return null;
	}
}
