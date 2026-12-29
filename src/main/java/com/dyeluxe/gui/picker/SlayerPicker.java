package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.slayer.SlayerDrop;

import java.util.List;

public final class SlayerPicker implements DropPicker {
	private static final int LIST_WIDTH = 205;
	private static final double MOST_OF_WIDTH = 0.55;
	private static final int GAP = 8;
	private static final int CORNER = 4;
	private static final int HEADER_HEIGHT = 22;
	private static final int TITLE_LEFT = 8;

	private final Painter draw;
	private final BossDropdown bosses;
	private final BossView view;
	private final DropList list;
	private final AllSwitch allSwitch;
	private final Label title = new Label("Drops");

	public SlayerPicker(Painter draw, Pointer pointer, FrameClock clock, Accent accent, OpenPopup openPopup) {
		this.draw = draw;
		bosses = new BossDropdown(draw, pointer, accent, openPopup);
		view = new BossView(draw, pointer, clock);
		list = new DropList(draw, pointer, clock, accent, RowLook.SMALL, LIST_WIDTH);
		allSwitch = new AllSwitch(draw, pointer, clock, accent);
	}

	@Override
	public void draw(HitBox area, boolean canHover, boolean isCurrentPage) {
		List<SlayerDrop> drops = bosses.chosen().drops();
		list.show(drops);
		allSwitch.show(drops);

		int width = area.right() - area.left();
		int listRight = area.left() + (int) Math.min(draw.pixels(LIST_WIDTH), width * MOST_OF_WIDTH);
		view.draw(bosses.chosen(), listRight + draw.pixels(GAP), area.top(), area.right(), area.bottom());

		int listTop = area.top() + draw.pixels(BossDropdown.HEIGHT + GAP);
		int headerHeight = draw.pixels(HEADER_HEIGHT);
		draw.round(area.left(), listTop, listRight, area.bottom(), draw.pixels(CORNER), Palette.TILE);
		draw.roundTop(area.left(), listTop, listRight, listTop + headerHeight, draw.pixels(CORNER), Palette.STRIP);
		int titleTop = listTop + (headerHeight - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(title, area.left() + draw.pixels(TITLE_LEFT), titleTop, Palette.NAME, true);
		allSwitch.draw(listTop, listRight, headerHeight, isCurrentPage);
		list.draw(area.left(), listTop + headerHeight, listRight, area.bottom(), canHover, isCurrentPage);
		bosses.drawButton(area.left(), area.top(), listRight, canHover);
	}

	@Override
	public void click() {
		if (!bosses.clickButton() && !allSwitch.click()) list.click();
	}

	@Override
	public boolean scroll(double amount) {
		return list.scroll(amount);
	}
}
