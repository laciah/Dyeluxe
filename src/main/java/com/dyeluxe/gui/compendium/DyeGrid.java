package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.OpeningAnimation;

import java.util.List;

final class DyeGrid {
	private static final int LAST_RISING_ROW = 4;
	private static final int NARROWEST_NAME = 10;

	private final Painter draw;
	private final Pointer pointer;
	private final OpeningAnimation opening;
	private final DyeCounts counts;
	private final DyeNames names;
	private final DyeTile tile;
	private final GridRows rows;
	private final HeadSpins spins;
	private DyeEntry hovered;

	DyeGrid(Painter draw, Pointer pointer, FrameClock clock, OpeningAnimation opening, DyeCounts counts, DyeHeadPainter heads) {
		this.draw = draw;
		this.pointer = pointer;
		this.opening = opening;
		this.counts = counts;
		names = new DyeNames(draw);
		tile = new DyeTile(draw, heads);
		rows = new GridRows(draw, names, tile);
		spins = new HeadSpins(clock);
	}

	DyeEntry hovered() {
		return hovered;
	}

	void forgetHovered() {
		hovered = null;
	}

	void stopSpinning() {
		spins.stopAll();
	}

	int scrollStep() {
		return (tile.height(1) + draw.pixels(GridRows.GAP)) / 2;
	}

	private int tileWidth() {
		WindowLayout window = draw.window();
		return (window.contentRight() - window.pageLeft() - draw.pixels(GridRows.GAP) * (GridRows.COLUMNS - 1)) / GridRows.COLUMNS;
	}

	int layOut(List<DyeEntry> dyes) {
		int numberWidth = draw.width(counts.most().text());
		int padding = draw.pixels(DyeTile.PADDING);
		int nameRoom = tileWidth() - 2 - padding - numberWidth - 2 * padding;
		rows.layOut(dyes, Math.max(NARROWEST_NAME, nameRoom / draw.onePixel()));
		return rows.totalHeight();
	}

	void draw(List<DyeEntry> dyes, int gridTop, int viewTop, int viewBottom, boolean isCurrentPage, boolean canHover) {
		int left = draw.window().pageLeft();
		int width = tileWidth();
		int step = width + draw.pixels(GridRows.GAP);
		boolean mouseInside = canHover && pointer.in(left, viewTop, draw.window().contentRight(), viewBottom);
		int firstRow = rows.firstVisible(viewTop - gridTop);
		for (int index = 0; index < dyes.size(); index++) {
			int row = index / GridRows.COLUMNS;
			int tileLeft = left + (index % GridRows.COLUMNS) * step;
			int top = gridTop + rows.top(row);
			int bottom = top + rows.height(row);
			if (bottom < viewTop || top > viewBottom) continue;
			DyeEntry dye = dyes.get(index);
			boolean over = mouseInside && pointer.in(tileLeft, top, tileLeft + width, bottom);
			if (over) hovered = dye;
			if (!draw.beginSlideIn(opening.row(Math.min(LAST_RISING_ROW, Math.max(0, row - firstRow))))) continue;
			HeadSpin spin = isCurrentPage ? spins.step(dye.name(), over) : null;
			tile.draw(dye, counts.of(dye), names.lines(dye), spin, over, tileLeft, top, tileLeft + width, bottom);
			draw.endSlideIn();
		}
	}
}
