package com.dyeluxe.gui;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.widget.SearchField;
import net.minecraft.network.chat.Component;

final class MenuHeader {
	private static final int LOGO_LEFT = 12;
	private static final int SEARCH_WIDTH = 120;
	private static final int SEARCH_HEIGHT = 16;
	private static final int SEARCH_RIGHT = 30;
	private static final int SEARCH_PADDING = 6;
	private static final int SEARCH_CORNER = 3;
	private static final int BORDER = 1;
	private static final int CROSS_RIGHT = 5;
	private static final int CROSS_GAP = 4;
	private static final int CLEAR_EXTRA = 3;
	private static final int CLOSE_RIGHT = 18;
	private static final int CLOSE_TOP = 10;
	private static final int CLOSE_AREA_LEFT = 5;
	private static final int CLOSE_AREA_RIGHT = 11;
	private static final int CLOSE_AREA_EDGE = 4;

	private final Painter draw;
	private final WindowLayout window;
	private final Pointer pointer;
	private final OpeningAnimation opening;
	private final Component logo = ChatText.logo("DYELUXE");
	private final Label cross = new Label("x");
	private final HitBox clear = new HitBox();

	MenuHeader(Painter draw, Pointer pointer, OpeningAnimation opening) {
		this.draw = draw;
		this.pointer = pointer;
		this.opening = opening;
		window = draw.window();
	}

	void drawLogo() {
		if (!draw.beginSlideIn(opening.logo())) return;
		int scale = draw.onePixel() + 1;
		int left = window.left() + draw.pixels(LOGO_LEFT);
		int top = window.top() + (draw.pixels(WindowLayout.HEADER_HEIGHT) - Painter.TEXT_HEIGHT * scale) / 2;
		draw.scaledText(logo, left, top, scale, Palette.WHITE, true);
		draw.endSlideIn();
	}

	void drawSearchAndClose(SearchField search, boolean canHover) {
		if (!draw.beginSlideIn(opening.search())) return;
		if (search == null) clear.clear();
		else drawSearch(search, canHover);
		int colour = canHover && overClose() ? Palette.TAB_TEXT_CHOSEN : Palette.TAB_TEXT;
		draw.text(cross, closeLeft(), window.top() + draw.pixels(CLOSE_TOP), colour, true);
		draw.endSlideIn();
	}

	private void drawSearch(SearchField search, boolean canHover) {
		int width = draw.pixels(SEARCH_WIDTH);
		int height = draw.pixels(SEARCH_HEIGHT) + 2 * BORDER;
		int right = window.right() - draw.pixels(SEARCH_RIGHT);
		int left = right - width;
		int top = window.top() + (draw.pixels(WindowLayout.HEADER_HEIGHT) - height) / 2;
		int bottom = top + height;
		boolean hovered = canHover && pointer.in(left, top, right, bottom);
		boolean typed = !search.text().isEmpty();
		int roomForCross = typed ? draw.width(cross) + draw.pixels(CROSS_GAP) : 0;

		draw.framed(left, top, right, bottom, draw.pixels(SEARCH_CORNER), searchEdge(search.focused(), hovered), Palette.SEARCH);
		search.place(left, top, right, bottom, draw.pixels(SEARCH_PADDING), roomForCross);
		search.draw();
		if (typed) drawClear(search, top, right, bottom, canHover);
		else clear.clear();
	}

	private static int searchEdge(boolean focused, boolean hovered) {
		if (focused) return Palette.SEARCH_FOCUS;
		return hovered ? Palette.SEARCH_HOVER : Palette.SEARCH_LINE;
	}

	private void drawClear(SearchField search, int top, int right, int bottom, boolean canHover) {
		int crossLeft = right - BORDER - draw.pixels(CROSS_RIGHT) - draw.width(cross);
		clear.set(crossLeft - draw.pixels(CLEAR_EXTRA), top, right, bottom);
		int colour = canHover && pointer.in(clear) ? Palette.TYPED : Palette.COUNT;
		draw.text(cross, crossLeft, search.textY(), colour, false);
	}

	private int closeLeft() {
		return window.right() - draw.pixels(CLOSE_RIGHT);
	}

	boolean overClose() {
		int left = closeLeft() - draw.pixels(CLOSE_AREA_LEFT);
		int right = closeLeft() + draw.pixels(CLOSE_AREA_RIGHT);
		int top = window.top() + draw.pixels(CLOSE_AREA_EDGE);
		int bottom = window.top() + draw.pixels(WindowLayout.HEADER_HEIGHT - CLOSE_AREA_EDGE);
		return pointer.in(left, top, right, bottom);
	}

	boolean clickClear(SearchField search) {
		if (!pointer.in(clear)) return false;
		search.empty();
		search.setFocused(true);
		return true;
	}
}
