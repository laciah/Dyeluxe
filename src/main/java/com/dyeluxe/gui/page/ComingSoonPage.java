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
	private final PageScroll scroll;
	private final Label soon = new Label("Coming soon");

	public ComingSoonPage(Painter draw, OpeningAnimation opening, PageScroll scroll) {
		this.draw = draw;
		this.opening = opening;
		this.scroll = scroll;
	}

	@Override
	public void draw(boolean isCurrentPage) {
		if (isCurrentPage) scroll.nothingToScroll();
		if (!draw.beginSlideIn(opening.page())) return;
		WindowLayout window = draw.window();
		int left = (window.sidebarRight() + window.right() - draw.width(soon)) / 2;
		int top = (window.sidebarTop() + window.bottom() - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(soon, left, top, Palette.COUNT, true);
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
		return amount != 0;
	}

	@Override
	public SearchField search() {
		return null;
	}
}
