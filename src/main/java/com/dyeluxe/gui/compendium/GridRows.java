package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Painter;

import java.util.List;

final class GridRows {
	static final int COLUMNS = 4;
	static final int GAP = 8;

	private final Painter draw;
	private final DyeNames names;
	private final DyeTile tile;

	private List<DyeEntry> dyes;
	private int nameWidth;
	private int version;
	private int[] tops = {0};
	private int[] heights = {};

	GridRows(Painter draw, DyeNames names, DyeTile tile) {
		this.draw = draw;
		this.names = names;
		this.tile = tile;
	}

	void layOut(List<DyeEntry> newDyes, int newNameWidth) {
		int now = draw.window().version();
		if (newDyes == dyes && newNameWidth == nameWidth && now == version) return;
		dyes = newDyes;
		nameWidth = newNameWidth;
		version = now;
		names.setWidth(newNameWidth);
		int rows = (dyes.size() + COLUMNS - 1) / COLUMNS;
		tops = new int[rows + 1];
		heights = new int[rows];
		for (int row = 0; row < rows; row++) {
			heights[row] = tile.height(mostNameLines(row));
			tops[row + 1] = tops[row] + heights[row] + draw.pixels(GAP);
		}
	}

	private int mostNameLines(int row) {
		int first = row * COLUMNS;
		int end = Math.min(dyes.size(), first + COLUMNS);
		int most = 1;
		for (int index = first; index < end; index++) most = Math.max(most, names.lines(dyes.get(index)).size());
		return most;
	}

	int totalHeight() {
		return tops[heights.length] - draw.pixels(GAP);
	}

	int top(int row) {
		return tops[row];
	}

	int height(int row) {
		return heights[row];
	}

	int firstVisible(int scrolled) {
		int row = 0;
		while (row < heights.length - 1 && tops[row + 1] < scrolled) row++;
		return row;
	}
}
