package com.dyeluxe.gui.page;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SmoothScroll;
import com.dyeluxe.gui.tab.Tab;
import com.dyeluxe.gui.widget.Scrollbar;

import java.util.EnumMap;
import java.util.Map;

public final class PageScroll {
	private static final Map<Tab, SmoothScroll> KEPT = new EnumMap<>(Tab.class);

	static {
		for (Tab tab : Tab.ALL) KEPT.put(tab, new SmoothScroll());
	}

	private final Painter draw;
	private final FrameClock clock;
	private int max;

	public PageScroll(Painter draw, FrameClock clock) {
		this.draw = draw;
		this.clock = clock;
	}

	public void jumpToTop(Tab tab) {
		KEPT.get(tab).jumpToTop();
	}

	public void slideToTop(Tab tab) {
		KEPT.get(tab).slideToTop();
	}

	public void moveBy(Tab tab, int pixels) {
		KEPT.get(tab).moveBy(pixels, max);
	}

	public void nothingToScroll() {
		max = 0;
	}

	public int follow(Tab tab, int contentHeight, int viewHeight, boolean isCurrentPage) {
		int room = Math.max(0, contentHeight - viewHeight);
		SmoothScroll scroll = KEPT.get(tab);
		scroll.keepTargetWithin(room);
		scroll.keepShownWithin(room);
		if (isCurrentPage) {
			max = room;
			scroll.follow(clock.seconds());
		}
		return scroll.pixels();
	}

	public void drawBar(Tab tab, int top, int height, int contentHeight) {
		if (max <= 0) return;
		Scrollbar.draw(draw, draw.window().pageRight(), top, height, contentHeight, KEPT.get(tab).share(max));
	}
}
