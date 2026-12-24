package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.page.PageScroll;
import com.dyeluxe.gui.tab.Tab;
import com.dyeluxe.gui.widget.DyeSearchText;
import net.minecraft.network.chat.Component;

import java.util.List;

final class DyeListPage {
	private static final int GAP_ABOVE_LIST = 10;
	private static final int GAP_UNDER_NOTICE = 10;
	private static final int NOTICE_RIGHT_GAP = 4;
	private static final int EMPTY_LIST_HEIGHT = 12;
	private static final int EMPTY_TEXT_TOP = 4;

	private static final Component NONE_DROPPED = Component.literal("You haven't dropped any dyes yet");
	private static final Component NONE_OF_THESE = Component.literal("You haven't dropped any of these yet");
	private static final Component NONE_BOUGHT = Component.literal("You haven't bought any of these yet");

	private final Painter draw;
	private final Pointer pointer;
	private final OpeningAnimation opening;
	private final PageScroll scroll;
	private final DyeFilter filter;
	private final DyeSearch dyeSearch;
	private final CompendiumHeading heading;
	private final SourceButtons buttons;
	private final DyeListNotice notice;
	private final DyeGrid grid;

	DyeListPage(Painter draw, Pointer pointer, FrameClock clock, OpeningAnimation opening, Accent accent, PageScroll scroll,
			DyeFilter filter, DyeSearch dyeSearch, DyeHeadPainter heads) {
		this.draw = draw;
		this.pointer = pointer;
		this.opening = opening;
		this.scroll = scroll;
		this.filter = filter;
		this.dyeSearch = dyeSearch;
		heading = new CompendiumHeading(draw, pointer, clock, accent, filter, dyeSearch);
		buttons = new SourceButtons(draw, pointer, accent, filter);
		notice = new DyeListNotice(draw);
		grid = new DyeGrid(draw, pointer, clock, opening, dyeSearch.counts(), heads);
	}

	private int listTop() {
		return buttons.bottom() + draw.pixels(GAP_ABOVE_LIST);
	}

	void draw(String typed, boolean isCurrentPage, boolean canHover) {
		if (draw.beginSlideIn(opening.heading())) {
			heading.draw(typed, isCurrentPage);
			buttons.draw(isCurrentPage && !opening.running());
			draw.endSlideIn();
		}
		if (isCurrentPage) grid.forgetHovered();
		drawList(typed, isCurrentPage, canHover);
	}

	private void drawList(String typed, boolean isCurrentPage, boolean canHover) {
		WindowLayout window = draw.window();
		List<DyeEntry> dyes = dyeSearch.shown(typed);
		int left = window.pageLeft();
		int noticeRight = window.contentRight() - draw.pixels(NOTICE_RIGHT_GAP);
		int top = listTop();
		int bottom = window.pageBottom();
		boolean noticed = notice.needed();
		int above = noticed ? notice.height(left, noticeRight) + draw.pixels(GAP_UNDER_NOTICE) : 0;
		int contentHeight = above + (dyes.isEmpty() ? draw.pixels(EMPTY_LIST_HEIGHT) : grid.layOut(dyes));
		int contentTop = top - scroll.follow(Tab.COMPENDIUM, contentHeight, bottom - top, isCurrentPage);

		draw.clip(left - draw.pixels(2), top, window.pageRight(), bottom);
		if (noticed && draw.beginSlideIn(opening.page())) {
			notice.draw(left, contentTop, noticeRight);
			draw.endSlideIn();
		}
		if (dyes.isEmpty()) draw.text(nothingToShow(typed), left, contentTop + above + draw.pixels(EMPTY_TEXT_TOP), Palette.COUNT, false);
		else grid.draw(dyes, contentTop + above, top, bottom, isCurrentPage, canHover);
		draw.unclip();
		if (!dyes.isEmpty() && draw.beginSlideIn(opening.page())) {
			scroll.drawBar(Tab.COMPENDIUM, top, bottom - top, contentHeight);
			draw.endSlideIn();
		}
	}

	private Component nothingToShow(String typed) {
		if (!filter.obtainedOnly() || !typed.isBlank()) return DyeSearchText.NO_MATCH;
		if (filter.source() == null) return NONE_DROPPED;
		return filter.isSource("Bought") ? NONE_BOUGHT : NONE_OF_THESE;
	}

	DyeEntry hovered() {
		return grid.hovered();
	}

	void forgetHover() {
		grid.forgetHovered();
		grid.stopSpinning();
	}

	boolean pointerInList() {
		return pointer.between(listTop(), draw.window().pageBottom());
	}

	boolean clickSource() {
		return buttons.click() && toTop();
	}

	boolean clickObtained() {
		return heading.click() && toTop();
	}

	private boolean toTop() {
		scroll.slideToTop(Tab.COMPENDIUM);
		return true;
	}

	void scrollBy(double amount) {
		scroll.moveBy(Tab.COMPENDIUM, -(int) Math.round(amount * grid.scrollStep()));
	}
}
