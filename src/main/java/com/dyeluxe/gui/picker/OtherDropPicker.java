package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.other.OtherDrop;

import java.util.List;

public final class OtherDropPicker implements DropPicker {
	private static final int CORNER = 4;
	private static final int HEADER_HEIGHT = 26;
	private static final int NARROWEST_COLUMN = 185;

	private final Painter draw;
	private final KindTabs tabs;
	private final DropList list;
	private final AllSwitch allSwitch;

	public OtherDropPicker(Painter draw, Pointer pointer, FrameClock clock, Accent accent) {
		this.draw = draw;
		tabs = new KindTabs(draw, pointer, accent);
		list = new DropList(draw, pointer, clock, accent, RowLook.BIG, NARROWEST_COLUMN);
		allSwitch = new AllSwitch(draw, pointer, clock, accent);
	}

	@Override
	public void draw(HitBox area, boolean canHover, boolean isCurrentPage) {
		List<OtherDrop> drops = tabs.chosen().drops();
		list.show(drops);
		allSwitch.show(drops);

		int headerHeight = draw.pixels(HEADER_HEIGHT);
		draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER), Palette.TILE);
		draw.roundTop(area.left(), area.top(), area.right(), area.top() + headerHeight, draw.pixels(CORNER), Palette.STRIP);
		tabs.draw(area.left(), area.top(), headerHeight, canHover);
		allSwitch.draw(area.top(), area.right(), headerHeight, isCurrentPage);
		list.draw(area.left(), area.top() + headerHeight, area.right(), area.bottom(), canHover, isCurrentPage);
	}

	@Override
	public void click() {
		if (!tabs.click() && !allSwitch.click()) list.click();
	}

	@Override
	public boolean scroll(double amount) {
		return list.scroll(amount);
	}
}
