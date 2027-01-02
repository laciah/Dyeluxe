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
	private static final int TITLE_HEIGHT = 20;
	private static final int DROPDOWN_ABOVE_LIST = 27;

	private final Painter draw;
	private final BossDropdown bosses;
	private final BossView view;
	private final DropBox box;
	private final HitBox boxArea = new HitBox();

	public SlayerPicker(Painter draw, Pointer pointer, FrameClock clock, Accent accent, OpenPopup openPopup) {
		this.draw = draw;
		bosses = new BossDropdown(draw, pointer, accent, openPopup);
		view = new BossView(draw, pointer, clock);
		box = new DropBox(draw, pointer, clock, accent, RowLook.SMALL, LIST_WIDTH, null);
	}

	@Override
	public int titleHeight() {
		return TITLE_HEIGHT;
	}

	@Override
	public int titleRoom(int width) {
		return listWidth(width);
	}

	@Override
	public boolean hasButtonAt(Pointer pointer) {
		return bosses.hasButtonAt(pointer);
	}

	private int listWidth(int width) {
		return (int) Math.min(draw.pixels(LIST_WIDTH), width * MOST_OF_WIDTH);
	}

	@Override
	public void draw(HitBox area, double brightness, boolean canHover, boolean isCurrentPage) {
		box.show(bosses.chosen().drops());
		int boxRight = area.left() + listWidth(area.right() - area.left());
		int viewLeft = boxRight + draw.pixels(GAP);
		view.draw(bosses.chosen(), viewLeft, area.top(), area.right(), area.bottom());
		boxArea.set(area.left(), area.top(), boxRight, area.bottom());
		box.draw(boxArea, brightness, canHover, isCurrentPage);
		bosses.drawButton(viewLeft, area.top() - draw.pixels(DROPDOWN_ABOVE_LIST), area.right(), canHover);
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
