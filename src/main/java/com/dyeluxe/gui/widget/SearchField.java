package com.dyeluxe.gui.widget;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import java.util.function.Consumer;

public final class SearchField {
	private static final int LONGEST_SEARCH = 32;
	private static final long BLINK_MILLIS = 500;
	private static final int BORDER = 1;
	private static final int TEXT_TOP = 4;
	private static final int HIGHLIGHT_OPACITY = 0x66;
	private static final int TYPING_BOX_WIDTH = 200;
	private static final int TYPING_BOX_HEIGHT = 12;

	private final Painter draw;
	private final Accent accent;
	private final Component hint;
	private final EditBox box;

	private final HitBox area = new HitBox();
	private int textX;
	private int textY;
	private int room;
	private int start;
	private int end;

	private Component visible;
	private String visibleOf;
	private int visibleCursor;
	private int visibleRoom;
	private int visibleVersion;

	public SearchField(Painter draw, Accent accent, Component hint, Consumer<String> onChange) {
		this.draw = draw;
		this.accent = accent;
		this.hint = hint;
		box = new EditBox(draw.font(), 0, 0, TYPING_BOX_WIDTH, TYPING_BOX_HEIGHT, Component.empty());
		box.setMaxLength(LONGEST_SEARCH);
		box.setBordered(false);
		box.setFocused(false);
		box.setResponder(onChange);
	}

	public void place(int left, int top, int right, int bottom, int inset, int reserved) {
		area.set(left, top, right, bottom);
		textX = left + BORDER + inset;
		textY = top + BORDER + draw.pixels(TEXT_TOP);
		room = right - BORDER - inset - textX - reserved;
	}

	public int textY() {
		return textY;
	}

	public String text() {
		return box.getValue();
	}

	public boolean focused() {
		return box.isFocused();
	}

	public void setFocused(boolean focused) {
		box.setFocused(focused);
	}

	public void empty() {
		box.setValue("");
	}

	public boolean keyPressed(KeyEvent event) {
		return box.keyPressed(event);
	}

	public boolean charTyped(CharacterEvent event) {
		return box.charTyped(event);
	}

	public boolean click(Pointer pointer, boolean select) {
		boolean hit = pointer.in(area);
		box.setFocused(hit);
		if (!hit) return false;
		String value = box.getValue();
		int index = start;
		while (index < value.length() && letterMiddle(value, index) < pointer.mouseX()) index++;
		box.moveCursorTo(index, select);
		return true;
	}

	private int letterMiddle(String value, int index) {
		return textX + width(value, start, index + 1) - width(value, index, index + 1) / 2;
	}

	private int width(String value, int from, int to) {
		return draw.width(value.substring(from, to));
	}

	public void draw() {
		String value = box.getValue();
		int cursor = Math.min(box.getCursorPosition(), value.length());
		boolean caret = box.isFocused() && (System.currentTimeMillis() / BLINK_MILLIS) % 2 == 0;
		if (value.isEmpty()) {
			start = 0;
			visibleOf = null;
			draw.text(hint, textX, textY, Palette.SEARCH_HINT, false);
			if (caret) drawCaret(textX - draw.onePixel());
			return;
		}
		showCursor(value, cursor);
		drawSelection(value, cursor);
		draw.text(visible, textX, textY, Palette.TYPED, false);
		if (caret) drawCaret(textX + width(value, start, cursor) - (cursor == start ? draw.onePixel() : 0));
	}

	private void showCursor(String value, int cursor) {
		int version = draw.window().version();
		if (value.equals(visibleOf) && cursor == visibleCursor && room == visibleRoom && version == visibleVersion) return;
		start = Math.min(start, cursor);
		while (start < cursor && width(value, start, cursor) > room - draw.onePixel() * 2) start++;
		end = start;
		while (end < value.length() && width(value, start, end + 1) <= room) end++;
		visible = Component.literal(value.substring(start, end));
		visibleOf = value;
		visibleCursor = cursor;
		visibleRoom = room;
		visibleVersion = version;
	}

	private void drawSelection(String value, int cursor) {
		String chosen = box.getHighlighted();
		if (chosen.isEmpty()) return;
		int other = value.startsWith(chosen, cursor) ? cursor + chosen.length() : cursor - chosen.length();
		int from = Math.max(Math.min(cursor, other), start);
		int to = Math.min(Math.max(cursor, other), end);
		if (to <= from) return;
		int left = textX + width(value, start, from);
		int right = textX + width(value, start, to);
		draw.fill(left, textY - draw.onePixel(), right, textBottom(), ARGB.color(HIGHLIGHT_OPACITY, accent.bright()));
	}

	private int textBottom() {
		return textY + draw.pixels(Painter.TEXT_HEIGHT);
	}

	private void drawCaret(int caretLeft) {
		int width = Math.max(1, draw.onePixel() / 2);
		draw.fill(caretLeft, textY - draw.onePixel(), caretLeft + width, textBottom(), Palette.CARET);
	}
}
