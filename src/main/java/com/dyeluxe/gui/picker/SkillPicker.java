package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.skill.Skill;

public final class SkillPicker implements DropPicker {
	private static final int NARROWEST_COLUMN = 185;

	private final GroupTabs groups;
	private final DropBox box;

	public SkillPicker(Skill skill, Painter draw, Pointer pointer, FrameClock clock, Accent accent) {
		groups = new GroupTabs(draw, pointer, clock, accent, skill.groups());
		box = new DropBox(draw, pointer, clock, accent, RowLook.BIG, NARROWEST_COLUMN, groups);
	}

	@Override
	public void draw(HitBox area, double brightness, boolean canHover, boolean isCurrentPage) {
		box.show(groups.chosen().drops());
		box.draw(area, brightness, canHover, isCurrentPage);
	}

	@Override
	public void click() {
		box.click();
	}

	@Override
	public boolean scroll(double amount) {
		return box.scroll(amount);
	}
}
