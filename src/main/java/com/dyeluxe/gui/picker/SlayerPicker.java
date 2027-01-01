package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.popup.OpenPopup;

public final class SlayerPicker implements DropPicker {
	private static final int LIST_WIDTH = 205;
	private static final double MOST_OF_WIDTH = 0.55;
	private static final int GAP = 8;

	private final Painter draw;
	private final BossDropdown bosses;
	private final BossView view;
	private final DropBox box;
	private final HitBox boxArea = new HitBox();

	public SlayerPicker(Painter draw, Pointer pointer, FrameClock clock, Accent accent, OpenPopup openPopup) {
		this.draw = draw;
		bosses = new BossDropdown(draw, pointer, accent, openPopup);
		view = new BossView(draw, pointer, clock);
		box = new DropBox(draw, pointer, clock, accent, RowLook.SMALL, LIST_WIDTH);
	}

	@Override
	public void draw(HitBox area, double brightness, boolean canHover, boolean isCurrentPage) {
		box.show(bosses.chosen().drops());
		int width = area.right() - area.left();
		int boxRight = area.left() + (int) Math.min(draw.pixels(LIST_WIDTH), width * MOST_OF_WIDTH);
		view.draw(bosses.chosen(), boxRight + draw.pixels(GAP), area.top(), area.right(), area.bottom());
		boxArea.set(area.left(), area.top() + draw.pixels(BossDropdown.HEIGHT + GAP), boxRight, area.bottom());
		box.draw(boxArea, brightness, canHover, isCurrentPage);
		bosses.drawButton(area.left(), area.top(), boxRight, canHover);
	}

	@Override
	public void click() {
		if (!bosses.clickButton()) box.click();
	}

	@Override
	public boolean scroll(double amount) {
		return box.scroll(amount);
	}
}
