package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.page.MenuPage;
import com.dyeluxe.gui.page.PageScroll;
import com.dyeluxe.gui.tab.Tab;
import com.dyeluxe.gui.widget.HoverHint;
import com.dyeluxe.gui.widget.SearchField;
import net.minecraft.network.chat.Component;

import java.util.List;

final class OptionsPage implements MenuPage {
	private static final int COLUMN_GAP = 24;
	private static final int GAP_BEFORE_PICKER = 16;
	private static final int PICKER_PAST_RIGHT = 5;
	private static final int GROUP_GAP = 18;
	private static final int WARNING_GAP = 14;
	private static final int SCROLL_STEP = 20;
	private static final int NO_MATCH_HEIGHT = 12;
	private static final int NO_MATCH_TOP = 4;
	private static final double WARNING_FADES_FASTER = 3;
	private static final Component NONE = Component.literal("No options match");

	private final Tab tab;
	private final OptionSearch options;
	private final OtherModsWarning warning;
	private final SearchField search;
	private final PickerSection picker;
	private final OptionRows rows;
	private final HoverHint hint;
	private final Painter draw;
	private final OpeningAnimation opening;
	private final PageScroll scroll;

	private List<OptionGroup> groups = List.of();

	OptionsPage(Tab tab, List<OptionGroup> all, OtherModsWarning warning, SearchField search, PickerSection picker, OptionRows rows, HoverHint hint,
			Painter draw, OpeningAnimation opening, PageScroll scroll) {
		this.tab = tab;
		options = new OptionSearch(all);
		this.warning = warning;
		this.search = search;
		this.picker = picker;
		this.rows = rows;
		this.hint = hint;
		this.draw = draw;
		this.opening = opening;
		this.scroll = scroll;
	}

	@Override
	public void draw(boolean isCurrentPage) {
		WindowLayout window = draw.window();
		int left = window.pageLeft();
		int right = window.contentRight();
		int top = window.pageTop();
		int height = window.pageBottom() - top;
		if (isCurrentPage) rows.forgetHovered();
		groups = options.matching(search.text());
		int half = (right - left - draw.pixels(COLUMN_GAP)) / 2;
		int optionsWidth = rows.widest(options.all());
		int besideLeft = left + optionsWidth + draw.pixels(GAP_BEFORE_PICKER);
		int besideRight = right + draw.pixels(PICKER_PAST_RIGHT);
		boolean beside = picker != null && picker.fitsBeside(besideRight - besideLeft);
		boolean single = beside || rows.widest(groups) > half;
		int wholeOrHalf = single ? right - left : half;
		int columnWidth = beside ? optionsWidth : wholeOrHalf;
		double warned = warning == null ? 0 : warning.follow(isCurrentPage);
		int warningHeight = warned > 0 ? warning.height(left, right) + draw.pixels(WARNING_GAP) : 0;
		int above = (int) Math.round(warningHeight * warned);
		boolean picking = picker != null && picker.matches(search.text());
		boolean nothingFound = groups.isEmpty() && !picking;
		int tallestColumn = Math.max(columnHeight(0, single), columnHeight(1, single));
		int columnsBottom = above + tallestColumn;
		int belowColumns = columnsBottom + (groups.isEmpty() ? 0 : draw.pixels(GROUP_GAP));
		int abovePicker = beside ? above : belowColumns;
		int pickerHeight = picking ? picker.height(height - abovePicker) : 0;
		int contentHeight = picking ? Math.max(abovePicker + pickerHeight, columnsBottom)
				: nothingFound ? above + draw.pixels(NO_MATCH_HEIGHT) : columnsBottom;
		int contentTop = top - scroll.follow(tab, contentHeight, height, isCurrentPage);

		draw.clip(left - draw.pixels(OptionRows.SIDE_PADDING), top, window.pageRight(), window.pageBottom());
		if (warned > 0) drawWarning(warned, left, right, contentTop, isCurrentPage);
		if (nothingFound) draw.text(NONE, left, contentTop + above + draw.pixels(NO_MATCH_TOP), Palette.COUNT, false);
		else drawColumns(left, right, columnWidth, contentTop + above, single, isCurrentPage);
		if (picking) drawPicker(beside ? besideLeft : left, beside ? besideRight : right, contentTop + abovePicker, pickerHeight, isCurrentPage);
		else if (picker != null) picker.hide();
		draw.unclip();
		if (draw.beginSlideIn(opening.page())) {
			scroll.drawBar(tab, top, height, contentHeight);
			draw.endSlideIn();
		}
	}

	private void drawPicker(int left, int right, int top, int height, boolean isCurrentPage) {
		if (!draw.beginSlideIn(opening.page())) return;
		picker.draw(left, right, top, height, isCurrentPage);
		draw.endSlideIn();
	}

	private static int column(OptionGroup group, boolean single) {
		return single ? 0 : group.column();
	}

	private int columnHeight(int column, boolean single) {
		int height = 0;
		for (OptionGroup group : groups) {
			if (column(group, single) != column) continue;
			if (height > 0) height += draw.pixels(GROUP_GAP);
			height += rows.height(group);
		}
		return height;
	}

	private void drawWarning(double shown, int left, int right, int contentTop, boolean isCurrentPage) {
		double before = draw.fade();
		draw.setFade(before * Math.max(0, 1 - (1 - shown) * WARNING_FADES_FASTER));
		if (draw.beginSlideIn(opening.page())) {
			warning.draw(left, right, contentTop, rows.canHover(left, right, isCurrentPage), isCurrentPage);
			draw.endSlideIn();
		}
		draw.setFade(before);
	}

	private void drawColumns(int left, int right, int columnWidth, int contentTop, boolean single, boolean isCurrentPage) {
		int[] next = {contentTop, contentTop};
		for (OptionGroup group : groups) {
			int column = column(group, single);
			int columnLeft = column == 0 ? left : right - columnWidth;
			int top = next[column];
			next[column] += rows.height(group) + draw.pixels(GROUP_GAP);
			if (!draw.beginSlideIn(opening.row(column))) continue;
			rows.draw(group, columnLeft, columnLeft + columnWidth, top, isCurrentPage);
			draw.endSlideIn();
		}
	}

	@Override
	public void drawOverlay(boolean canHover) {
		if (canHover) hint.draw(hoveredHint());
		else hint.hide();
	}

	private Component hoveredHint() {
		if (rows.hovered() != null) return rows.hovered().hint();
		return picker == null || !rows.inView() ? null : picker.hint();
	}

	@Override
	public boolean click(boolean settled) {
		if (!settled || !rows.inView()) return false;
		return warning != null && warning.click() || rows.click(groups) || picker != null && picker.click();
	}

	@Override
	public boolean scroll(double amount) {
		if (amount == 0) return false;
		if (picker != null && rows.inView() && picker.scroll(amount)) return true;
		scroll.moveBy(tab, -(int) Math.round(amount * draw.pixels(SCROLL_STEP)));
		return true;
	}

	@Override
	public SearchField search() {
		return search;
	}

	@Override
	public boolean warns() {
		return warning != null && warning.pending();
	}

	@Override
	public void leave() {
		hint.hide();
	}
}
