package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.rare.PickableDrop;

import java.util.List;

final class DropBox {
	private static final int CORNER = 4;
	private static final int HEADER_HEIGHT = 22;
	private static final int TITLE_LEFT = 8;
	private static final double DIVIDER = 0.5;

	private final Painter draw;
	private final DropList list;
	private final AllSwitch allSwitch;
	private final Label title = new Label("Drops");

	DropBox(Painter draw, Pointer pointer, FrameClock clock, Accent accent, RowLook look, int narrowestColumn) {
		this.draw = draw;
		list = new DropList(draw, pointer, clock, accent, look, narrowestColumn);
		allSwitch = new AllSwitch(draw, pointer, clock, accent);
	}

	void show(List<? extends PickableDrop> drops) {
		list.show(drops);
		allSwitch.show(drops);
	}

	void draw(HitBox area, double brightness, boolean canHover, boolean isCurrentPage) {
		int headerHeight = draw.pixels(HEADER_HEIGHT);
		int headerBottom = area.top() + headerHeight;
		int listTop = headerBottom + draw.pixels(DIVIDER);
		draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER), Palette.PILL);
		draw.fill(area.left(), headerBottom, area.right(), listTop, Palette.BORDER);
		int titleTop = area.top() + (headerHeight - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(title, area.left() + draw.pixels(TITLE_LEFT), titleTop, Palette.NAME, true);
		allSwitch.draw(area.top(), area.right(), headerHeight, isCurrentPage);
		list.draw(area.left(), listTop, area.right(), area.bottom(), brightness, canHover, isCurrentPage);
	}

	void click() {
		if (!allSwitch.click()) list.click();
	}

	boolean scroll(double amount) {
		return list.scroll(amount);
	}
}
