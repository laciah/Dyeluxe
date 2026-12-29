package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.gui.widget.SwitchPainter;
import com.dyeluxe.gui.widget.SwitchSize;
import com.dyeluxe.rare.PickableDrop;

import java.util.List;

final class AllSwitch {
	private static final int GAP = 6;
	private static final int RIGHT_PADDING = 8;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final SwitchPainter switches;
	private final SwitchMotion motion = new SwitchMotion();
	private final Label all = new Label("All");
	private final HitBox button = new HitBox();

	private List<? extends PickableDrop> drops = List.of();
	private Label count = new Label("");
	private int countedOn = -1;
	private int countedOf = -1;

	AllSwitch(Painter draw, Pointer pointer, FrameClock clock, Accent accent) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		switches = new SwitchPainter(draw, accent, SwitchSize.SMALL);
	}

	void show(List<? extends PickableDrop> newDrops) {
		drops = newDrops;
	}

	private boolean allAnimated() {
		return drops.stream().allMatch(PickableDrop::animated);
	}

	private Label count() {
		int animated = (int) drops.stream().filter(PickableDrop::animated).count();
		if (animated != countedOn || drops.size() != countedOf) {
			countedOn = animated;
			countedOf = drops.size();
			count = new Label(countedOn + "/" + countedOf);
		}
		return count;
	}

	void draw(int top, int right, int height, boolean isCurrentPage) {
		int gap = draw.pixels(GAP);
		int switchRight = right - draw.pixels(RIGHT_PADDING);
		int switchLeft = switchRight - switches.width();
		int switchTop = top + (height - draw.pixels(SwitchSize.SMALL.height())) / 2;
		switches.draw(switchLeft, switchTop, motion.follow(allAnimated(), isCurrentPage, clock.seconds()), 1);
		int textTop = top + (height - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		int allLeft = switchLeft - gap - draw.width(all);
		draw.text(all, allLeft, textTop, Palette.TAB_TEXT, true);
		Label animated = count();
		draw.text(animated, allLeft - gap - draw.width(animated), textTop, Palette.TAB_TEXT, true);
		button.set(allLeft, top, right, top + height);
	}

	boolean click() {
		if (!pointer.in(button)) return false;
		PickableDrop.setAnimated(drops, !allAnimated());
		return true;
	}
}
