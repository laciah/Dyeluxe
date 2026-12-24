package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.PixelIcons;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.gui.popup.Popup;
import com.dyeluxe.gui.widget.PillButton;
import com.dyeluxe.render.ColourMix;

abstract class Dropdown implements Popup {
	static final int TEXT_LEFT = 10;
	static final int TEXT_RIGHT = 22;
	static final int BORDER = 1;
	static final int PANEL_PADDING = 3;
	static final int PANEL_CORNER = 3;
	static final int GAP_ABOVE_PANEL = 2;
	static final int ROW_CORNER = 2;
	static final int ROW_TEXT_LEFT = 5;
	static final int ROW_TEXT_TOP = 3;

	private static final int BUTTON_HEIGHT = 16;
	private static final int BUTTON_TEXT_TOP = 4;
	private static final int ARROW_RIGHT = 16;
	private static final int ARROW_TOP = 6;
	private static final int ROW_HEIGHT = 14;

	final Painter draw;
	final Pointer pointer;
	final Accent accent;
	final OpenPopup openPopup;
	final HitBox button = new HitBox();
	final HitBox panel = new HitBox();
	int rowsTop;

	Dropdown(Painter draw, Pointer pointer, Accent accent, OpenPopup openPopup) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		this.openPopup = openPopup;
	}

	abstract int width();

	abstract void drawChosen(int left, int top, int right);

	void open() {
		openPopup.open(this);
	}

	@Override
	public boolean contains(Pointer pointer) {
		return pointer.in(panel);
	}

	void drawButton(int right, int rowTop, double rowGlow, boolean isCurrentPage) {
		int left = right - width();
		int top = rowTop + draw.pixels(1) - BORDER;
		int bottom = top + draw.pixels(BUTTON_HEIGHT) + 2 * BORDER;
		boolean isOpen = openPopup.is(this);
		int colour = PillButton.colour(isOpen ? 1 : rowGlow);
		draw.round(left, top, right, bottom, (bottom - top) / 2.0, colour);

		int insideLeft = left + BORDER;
		int insideTop = top + BORDER;
		int insideRight = right - BORDER;
		drawChosen(insideLeft + draw.pixels(TEXT_LEFT), insideTop + draw.pixels(BUTTON_TEXT_TOP), insideRight - draw.pixels(TEXT_RIGHT));
		int arrowColour = ColourMix.mix(Palette.ARROW, Palette.ARROW_HOVER, isOpen ? 1 : rowGlow);
		PixelIcons.arrow(draw, insideRight - draw.pixels(ARROW_RIGHT), insideTop + draw.pixels(ARROW_TOP), isOpen, arrowColour);
		if (isCurrentPage) button.set(left, top, right, bottom);
	}

	void drawPanelBackground() {
		draw.framed(panel.left(), panel.top(), panel.right(), panel.bottom(),
				draw.pixels(PANEL_CORNER), Palette.PANEL_LINE, Palette.PANEL);
	}

	int rowsLeft() {
		return panel.left() + BORDER + draw.pixels(PANEL_PADDING);
	}

	int rowsRight() {
		return panel.right() - BORDER - draw.pixels(PANEL_PADDING);
	}

	int rowHeight() {
		return draw.pixels(ROW_HEIGHT);
	}

	int rowUnderPointer(int rows) {
		if (!pointer.between(rowsTop, rowsTop + rows * rowHeight())) return -1;
		return (int) ((pointer.mouseY() - rowsTop) / rowHeight());
	}

	int hoveredRow(int left, int right, int rows) {
		boolean besideRows = pointer.mouseX() < left || pointer.mouseX() >= right;
		return besideRows ? -1 : rowUnderPointer(rows);
	}
}
