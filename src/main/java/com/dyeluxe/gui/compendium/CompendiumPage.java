package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.OpeningAnimation;
import com.dyeluxe.gui.page.MenuPage;
import com.dyeluxe.gui.page.PageScroll;
import com.dyeluxe.gui.tab.Tab;
import com.dyeluxe.gui.tab.TabSwitch;
import com.dyeluxe.gui.widget.DyeSearchText;
import com.dyeluxe.gui.widget.HoverHint;
import com.dyeluxe.gui.widget.SearchField;
import com.dyeluxe.render.Easing;

import java.util.concurrent.TimeUnit;

public final class CompendiumPage implements MenuPage {
	private static final long TURN_NANOS = TimeUnit.MILLISECONDS.toNanos(200);
	private static final int SLIDE_DISTANCE = 6;

	private static String openDye;

	private final Painter draw;
	private final FrameClock clock;
	private final OpeningAnimation opening;
	private final TabSwitch tabs;
	private final PageScroll scroll;
	private final SearchField search;
	private final DyeSearch dyeSearch;
	private final DyeListPage list;
	private final DyePage page;
	private final DyeTooltip tooltip;
	private final HoverHint hint;
	private String leavingDye;
	private long turnStart;

	public CompendiumPage(Painter draw, Pointer pointer, FrameClock clock, OpeningAnimation opening,
			Accent accent, TabSwitch tabs, PageScroll scroll) {
		this.draw = draw;
		this.clock = clock;
		this.opening = opening;
		this.tabs = tabs;
		this.scroll = scroll;
		search = new SearchField(draw, accent, DyeSearchText.HINT, typed -> scroll.slideToTop(Tab.COMPENDIUM));
		DyeFilter filter = new DyeFilter();
		dyeSearch = new DyeSearch(filter);
		DyeHeadPainter heads = new DyeHeadPainter(draw);
		list = new DyeListPage(draw, pointer, clock, opening, accent, scroll, filter, dyeSearch, heads);
		page = new DyePage(draw, pointer, clock, accent, dyeSearch.counts());
		tooltip = new DyeTooltip(draw, pointer, accent, dyeSearch.counts(), heads);
		hint = new HoverHint(draw, pointer, clock);
		if (openDye == null) scroll.jumpToTop(Tab.COMPENDIUM);
	}

	private void open(DyeEntry dye) {
		page.reset();
		search.setFocused(false);
		openDye = dye.name();
		list.forgetHover();
		turnStart = System.nanoTime();
	}

	@Override
	public boolean back() {
		if (openDye == null) return false;
		page.reset();
		openDye = null;
		turnStart = System.nanoTime();
		return true;
	}

	@Override
	public void leave() {
		leavingDye = openDye;
		if (openDye != null) {
			page.reset();
			openDye = null;
		}
		turnStart = 0;
	}

	@Override
	public void draw(boolean isCurrentPage) {
		if (isCurrentPage && turnStart != 0) turnPage();
		boolean canHover = isCurrentPage && tabs.settled() && !opening.running();
		DyeEntry dye = dyeSearch.named(isCurrentPage ? openDye : leavingDye);
		if (isCurrentPage && dye == null) openDye = null;
		if (dye == null) {
			list.draw(search.text(), isCurrentPage, canHover);
		} else if (draw.beginSlideIn(opening.heading())) {
			if (isCurrentPage) scroll.nothingToScroll();
			page.draw(dye, isCurrentPage, canHover);
			draw.endSlideIn();
		}
	}

	private void turnPage() {
		double turned = Math.min(1, (clock.now() - turnStart) / (double) TURN_NANOS);
		double shown = Easing.easeOut(turned);
		draw.setFade(draw.fade() * shown);
		draw.graphics().pose().translate(0, Math.round(draw.pixels(SLIDE_DISTANCE) * (1 - shown)));
		if (turned >= 1) turnStart = 0;
	}

	@Override
	public void drawOverlay(boolean canHover) {
		hint.draw(canHover && turnStart == 0 && openDye != null ? page.hint(openDye) : null);
		DyeEntry hovered = list.hovered();
		if (!canHover || turnStart != 0 || hovered == null) return;
		draw.graphics().nextStratum();
		tooltip.draw(hovered);
	}

	@Override
	public boolean click(boolean settled) {
		if (openDye != null) {
			if (settled) clickPage();
			return true;
		}
		if (!settled) return false;
		if (list.clickSource()) return true;
		DyeEntry hovered = list.hovered();
		if (hovered != null && list.pointerInList()) {
			open(hovered);
			return true;
		}
		return list.clickObtained();
	}

	private void clickPage() {
		if (page.overBack()) back();
		else page.clickPreview(openDye);
	}

	@Override
	public boolean scroll(double amount) {
		if (openDye != null) {
			page.scrollBy(amount);
			return true;
		}
		if (amount == 0) return false;
		list.scrollBy(amount);
		return true;
	}

	@Override
	public SearchField search() {
		return openDye == null ? search : null;
	}
}
