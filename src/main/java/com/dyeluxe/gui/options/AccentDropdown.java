package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.PixelIcons;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.gui.widget.DyeSearchText;
import com.dyeluxe.gui.widget.Scrollbar;
import com.dyeluxe.gui.widget.SearchField;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

final class AccentDropdown extends Dropdown {
	private static final int BUTTON_WIDTH = 104;
	private static final int PANEL_WIDTH = 118;
	private static final int SCROLLBAR_ROOM = 4;
	private static final int SMALLEST_SCROLLBAR = 8;
	private static final int BUTTON_SQUARE_ROOM = 14;
	private static final int ROW_SQUARE_ROOM = 13;
	private static final int ROW_SQUARE_TOP = 3;
	private static final int SEARCH_HEIGHT = 16;
	private static final int SEARCH_CORNER = 2;
	private static final int SEARCH_PADDING = 5;
	private static final int TICK_RIGHT = 19;
	private static final int TICK_TOP = 4;
	private static final int SEPARATOR_SIDE_GAP = 2;

	private final AccentDyes dyes;
	private final AccentList list;
	private final SearchField search;
	private int visibleRows;

	AccentDropdown(Painter draw, Pointer pointer, Accent accent, OpenPopup openPopup, AccentDyes dyes) {
		super(draw, pointer, accent, openPopup);
		this.dyes = dyes;
		list = new AccentList(dyes);
		search = new SearchField(draw, accent, DyeSearchText.HINT, list::search);
	}

	@Override
	int width() {
		return draw.pixels(BUTTON_WIDTH) + 2 * BORDER;
	}

	@Override
	void drawChosen(int left, int top, int right) {
		AccentChoice chosen = dyes.current();
		int textLeft = left;
		if (!chosen.random()) {
			PixelIcons.colourSquare(draw, left, top, chosen.rgb());
			textLeft += draw.pixels(BUTTON_SQUARE_ROOM);
		}
		draw.text(chosen.label().fitted(draw, right - textLeft), textLeft, top, Palette.NAME, true);
	}

	@Override
	void open() {
		super.open();
		search.empty();
		search.setFocused(false);
		list.showAll();
	}

	@Override
	public void draw() {
		int padding = draw.pixels(PANEL_PADDING);
		int right = button.right();
		int top = button.bottom() + draw.pixels(GAP_ABOVE_PANEL);
		int searchTop = top + BORDER + padding;
		int searchBottom = searchTop + draw.pixels(SEARCH_HEIGHT) + 2 * BORDER;
		visibleRows = list.visibleRows();
		rowsTop = searchBottom + padding;
		int bottom = rowsTop + visibleRows * rowHeight() + padding + BORDER;
		panel.set(right - draw.pixels(PANEL_WIDTH), top, right, bottom);
		drawPanelBackground();
		drawSearch(searchTop, searchBottom);
		if (list.size() == 0) drawNoMatch();
		else drawRows();
	}

	private void drawSearch(int top, int bottom) {
		boolean typing = search.focused() || !search.text().isEmpty();
		int edge = typing ? accent.bright() : Palette.PANEL_SEARCH_LINE;
		draw.framed(rowsLeft(), top, rowsRight(), bottom, draw.pixels(SEARCH_CORNER), edge, Palette.PANEL_SEARCH);
		search.place(rowsLeft(), top, rowsRight(), bottom, draw.pixels(SEARCH_PADDING), 0);
		search.draw();
	}

	private void drawNoMatch() {
		int left = rowsLeft() + draw.pixels(ROW_TEXT_LEFT);
		draw.text(DyeSearchText.NO_MATCH, left, rowsTop + draw.pixels(ROW_TEXT_TOP), Palette.COUNT, false);
	}

	private void drawRows() {
		boolean canScroll = list.size() > visibleRows;
		int left = rowsLeft();
		int right = canScroll ? rowsRight() - draw.pixels(SCROLLBAR_ROOM) : rowsRight();
		int hovered = hoveredRow(left, right, visibleRows);
		AccentChoice current = dyes.current();
		for (int row = 0; row < visibleRows; row++) {
			int index = list.first() + row;
			AccentChoice choice = list.get(index);
			if (choice == null) break;
			boolean lit = row == hovered || list.isMarked(index);
			drawRow(choice, left, right, rowsTop + row * rowHeight(), lit, choice.sameAs(current));
			if (choice.random() && index == 0 && list.size() > 1) drawLineUnderRandom(left, right);
		}
		if (canScroll) drawScrollbar();
	}

	private void drawRow(AccentChoice choice, int left, int right, int top, boolean lit, boolean chosen) {
		if (lit) draw.round(left, top, right, top + rowHeight(), draw.pixels(ROW_CORNER), Palette.ROW_HOVER);
		int textLeft = left + draw.pixels(ROW_TEXT_LEFT);
		if (!choice.random()) {
			PixelIcons.colourSquare(draw, textLeft, top + draw.pixels(ROW_SQUARE_TOP), choice.rgb());
			textLeft += draw.pixels(ROW_SQUARE_ROOM);
		}
		int tickLeft = right - draw.pixels(TICK_RIGHT);
		Label name = choice.label().fitted(draw, tickLeft - textLeft);
		draw.text(name, textLeft, top + draw.pixels(ROW_TEXT_TOP), chosen || lit ? Palette.WHITE : Palette.ROW_TEXT, false);
		if (chosen) PixelIcons.tick(draw, tickLeft, top + draw.pixels(TICK_TOP), accent.bright());
	}

	private void drawLineUnderRandom(int left, int right) {
		int sideGap = draw.pixels(SEPARATOR_SIDE_GAP);
		int bottom = rowsTop + rowHeight();
		draw.fill(left + sideGap, bottom - 1, right - sideGap, bottom, Palette.SEPARATOR);
	}

	private void drawScrollbar() {
		int height = visibleRows * rowHeight();
		int barHeight = Math.max(draw.pixels(SMALLEST_SCROLLBAR), height * visibleRows / list.size());
		double scrolled = list.first() / (double) (list.size() - visibleRows);
		Scrollbar.drawBar(draw, rowsRight(), rowsTop, height, barHeight, scrolled);
	}

	@Override
	public void click(boolean select) {
		if (search.click(pointer, select)) return;
		int row = rowUnderPointer(visibleRows);
		if (row >= 0) pick(list.get(list.first() + row));
	}

	private void pick(AccentChoice choice) {
		if (choice == null) return;
		dyes.pick(choice);
		openPopup.close();
	}

	@Override
	public boolean scroll(double amount) {
		if (amount == 0) return false;
		list.scrollBy(-(int) Math.signum(amount));
		return true;
	}

	@Override
	public void keyPressed(KeyEvent event) {
		if (event.isEscape()) {
			if (search.focused()) search.setFocused(false);
			else openPopup.close();
		} else if (event.isDown()) {
			list.markNext();
		} else if (event.isUp()) {
			list.markPrevious();
		} else if (event.isConfirmation()) {
			pick(list.marked());
		} else {
			search.keyPressed(event);
		}
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (!search.focused()) search.setFocused(true);
		search.charTyped(event);
		return true;
	}
}
