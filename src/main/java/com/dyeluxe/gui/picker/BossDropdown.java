package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.PixelIcons;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.slayer.SlayerBoss;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class BossDropdown {
	static final int HEIGHT = 22;

	private static final List<SlayerBoss> ALL = List.of(SlayerBoss.values());
	private static final int CORNER = 4;
	private static final int SIDE_PADDING = 6;
	private static final int FACE_TOP = 5;
	private static final int TEXT_LEFT = 24;
	private static final int TEXT_TOP = 7;
	private static final int ARROW_RIGHT = 15;
	private static final int ARROW_TOP = 9;
	private static final int GAP_ABOVE_MENU = 2;
	private static final int ROW_HEIGHT = 20;
	private static final int ROW_FACE_TOP = 4;
	private static final int ROW_TEXT_TOP = 6;
	private static final int BORDER = 1;
	private static final int MENU_PADDING = 2;
	private static final int ROW_CORNER = 2;

	private final Painter draw;
	private final Pointer pointer;
	private final Accent accent;
	private final BossFaces faces;
	private final Map<SlayerBoss, Label> names = new EnumMap<>(SlayerBoss.class);
	private final HitBox button = new HitBox();
	private final HitBox menu = new HitBox();
	private SlayerBoss chosen = SlayerBoss.REVENANT;
	private boolean open;

	BossDropdown(Painter draw, Pointer pointer, Accent accent) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		faces = new BossFaces(draw);
		for (SlayerBoss boss : ALL) names.put(boss, new Label(boss.label()));
	}

	SlayerBoss chosen() {
		return chosen;
	}

	boolean open() {
		return open;
	}

	void close() {
		open = false;
	}

	void drawButton(int left, int top, int right) {
		int bottom = top + draw.pixels(HEIGHT);
		button.set(left, top, right, bottom);
		boolean lit = open || pointer.in(button);
		draw.round(left, top, right, bottom, draw.pixels(CORNER), lit ? Palette.PILL_HOVER : Palette.PILL);
		faces.draw(chosen, left + draw.pixels(SIDE_PADDING), top + draw.pixels(FACE_TOP));
		int arrowLeft = right - draw.pixels(ARROW_RIGHT);
		int textLeft = left + draw.pixels(TEXT_LEFT);
		int textRoom = arrowLeft - draw.pixels(SIDE_PADDING) - textLeft;
		draw.text(names.get(chosen).fitted(draw, textRoom), textLeft, top + draw.pixels(TEXT_TOP), Palette.NAME, true);
		PixelIcons.arrow(draw, arrowLeft, top + draw.pixels(ARROW_TOP), open, lit ? Palette.ARROW_HOVER : Palette.ARROW);
	}

	void drawMenu() {
		if (!open) return;
		int top = button.bottom() + draw.pixels(GAP_ABOVE_MENU);
		int height = ALL.size() * draw.pixels(ROW_HEIGHT) + 2 * (BORDER + draw.pixels(MENU_PADDING));
		menu.set(button.left(), top, button.right(), top + height);
		draw.graphics().nextStratum();
		draw.framed(menu.left(), menu.top(), menu.right(), menu.bottom(), draw.pixels(CORNER), Palette.PANEL_LINE, Palette.PILL);
		SlayerBoss hovered = underPointer();
		for (SlayerBoss boss : ALL) drawRow(boss, boss == hovered);
	}

	private void drawRow(SlayerBoss boss, boolean hovered) {
		int edge = BORDER + draw.pixels(MENU_PADDING);
		int left = menu.left() + edge;
		int right = menu.right() - edge;
		int top = rowTop(boss);
		if (hovered) draw.round(left, top, right, top + draw.pixels(ROW_HEIGHT), draw.pixels(ROW_CORNER), Palette.PILL_ON_HOVERED_ROW);
		faces.draw(boss, menu.left() + draw.pixels(SIDE_PADDING), top + draw.pixels(ROW_FACE_TOP));
		int textLeft = menu.left() + draw.pixels(TEXT_LEFT);
		Label name = names.get(boss).fitted(draw, right - draw.pixels(SIDE_PADDING) - textLeft);
		int colour = hovered ? Palette.WHITE : Palette.ROW_TEXT;
		if (boss == chosen) colour = accent.bright();
		draw.text(name, textLeft, top + draw.pixels(ROW_TEXT_TOP), colour, true);
	}

	private int rowTop(SlayerBoss boss) {
		return menu.top() + BORDER + draw.pixels(MENU_PADDING) + ALL.indexOf(boss) * draw.pixels(ROW_HEIGHT);
	}

	private SlayerBoss underPointer() {
		if (!pointer.in(menu)) return null;
		for (SlayerBoss boss : ALL) {
			int top = rowTop(boss);
			if (pointer.between(top, top + draw.pixels(ROW_HEIGHT))) return boss;
		}
		return null;
	}

	boolean clickButton() {
		if (!pointer.in(button)) return false;
		open = !open;
		return true;
	}

	void clickMenu() {
		SlayerBoss boss = underPointer();
		if (boss != null) chosen = boss;
		open = false;
	}
}
