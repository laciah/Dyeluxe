package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.Glide;
import com.dyeluxe.rare.PickableDrop;

import java.util.List;

final class DropBox {
	private static final int CORNER = 4;
	private static final int HEADER_HEIGHT = 22;
	private static final int TITLE_LEFT = 8;
	private static final double DIVIDER = 0.5;
	private static final int LIST_FADE_MILLIS = 120;

	private final Painter draw;
	private final FrameClock clock;
	private final Glide listFade = new Glide(LIST_FADE_MILLIS);
	private final AllSwitch allSwitch;
	private final GroupTabs groups;
	private final Label title = new Label("Drops");
	private DropList list;
	private DropList leaving;

	DropBox(Painter draw, Pointer pointer, FrameClock clock, Accent accent, RowLook look, int narrowestColumn, GroupTabs groups) {
		this.draw = draw;
		this.clock = clock;
		this.groups = groups;
		list = new DropList(draw, pointer, clock, accent, look, narrowestColumn);
		leaving = new DropList(draw, pointer, clock, accent, look, narrowestColumn);
		allSwitch = new AllSwitch(draw, pointer, clock, accent);
	}

	void show(List<? extends PickableDrop> drops) {
		if (groups != null && list.showsOther(drops)) fadeToOtherList();
		list.show(drops);
		allSwitch.show(drops);
	}

	private void fadeToOtherList() {
		DropList old = list;
		list = leaving;
		leaving = old;
		list.clear();
		listFade.begin(clock.now());
	}

	void draw(HitBox area, double brightness, boolean canHover, boolean isCurrentPage) {
		int headerHeight = draw.pixels(HEADER_HEIGHT);
		int tabsTop = area.top() + headerHeight;
		int headerBottom = groups == null ? tabsTop : tabsTop + draw.pixels(GroupTabs.HEIGHT);
		int listTop = headerBottom + draw.pixels(DIVIDER);
		draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER), Palette.PILL);
		draw.fill(area.left(), headerBottom, area.right(), listTop, Palette.BORDER);
		int titleTop = area.top() + (headerHeight - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(title, area.left() + draw.pixels(TITLE_LEFT), titleTop, Palette.NAME, true);
		if (groups != null) groups.draw(area.left(), tabsTop, area.right(), canHover);
		allSwitch.draw(area.top(), area.right(), headerHeight, isCurrentPage);
		double shown = listFade.progress(clock.now());
		drawList(leaving, area, listTop, 1 - shown, brightness, false, false);
		drawList(list, area, listTop, shown, brightness, canHover, isCurrentPage);
	}

	private void drawList(DropList drawn, HitBox area, int top, double shown, double brightness, boolean canHover, boolean isCurrentPage) {
		if (!Painter.visible(shown)) return;
		double before = draw.fade();
		draw.setFade(before * shown);
		drawn.draw(area.left(), top, area.right(), area.bottom(), brightness, canHover, isCurrentPage);
		draw.setFade(before);
	}

	void click() {
		if (allSwitch.click()) return;
		if (groups != null && groups.click()) return;
		list.click();
	}

	boolean scroll(double amount) {
		return list.scroll(amount);
	}
}
