package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.Glide;
import com.dyeluxe.render.ColourMix;
import com.dyeluxe.skill.DropGroup;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class GroupTabs {
	static final int HEIGHT = 18;

	private static final int SIDE_PADDING = 8;
	private static final int WIDEST_GAP = 12;
	private static final double CHOSEN_LINE = 1;
	private static final int GLIDE_MILLIS = 140;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final Accent accent;
	private final List<DropGroup> groups;
	private final Map<DropGroup, Label> names = new EnumMap<>(DropGroup.class);
	private final Map<DropGroup, HitBox> buttons = new EnumMap<>(DropGroup.class);
	private final Glide glide = new Glide(GLIDE_MILLIS);
	private DropGroup chosen;
	private DropGroup previous;
	private double lineLeft;
	private double lineWidth;
	private double glideFromLeft;
	private double glideFromWidth;

	GroupTabs(Painter draw, Pointer pointer, FrameClock clock, Accent accent, List<DropGroup> groups) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.accent = accent;
		this.groups = groups;
		chosen = groups.getFirst();
		for (DropGroup group : groups) {
			names.put(group, new Label(group.label()));
			buttons.put(group, new HitBox());
		}
	}

	DropGroup chosen() {
		return chosen;
	}

	void draw(int left, int top, int right, boolean canHover) {
		int bottom = top + draw.pixels(HEIGHT);
		int textTop = top + (bottom - top - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		int gap = gap(right - left);
		double glided = glide.progress(clock.now());
		int nameLeft = left + draw.pixels(SIDE_PADDING);
		for (DropGroup group : groups) {
			Label name = names.get(group);
			int nameRight = nameLeft + draw.width(name);
			HitBox button = buttons.get(group);
			button.set(nameLeft - gap / 2, top, nameRight + gap / 2, bottom);
			draw.text(name, nameLeft, textTop, colour(group, glided, canHover && pointer.in(button)), true);
			if (group == chosen) glideLine(nameLeft - left, nameRight - draw.onePixel() - nameLeft, glided);
			nameLeft = nameRight + gap;
		}
		int shownLeft = left + (int) Math.round(lineLeft);
		int shownRight = shownLeft + (int) Math.round(lineWidth);
		draw.fill(shownLeft, bottom - draw.pixels(CHOSEN_LINE), shownRight, bottom, accent.bright());
	}

	private void glideLine(int toLeft, int toWidth, double glided) {
		lineLeft = glideFromLeft + (toLeft - glideFromLeft) * glided;
		lineWidth = glideFromWidth + (toWidth - glideFromWidth) * glided;
	}

	private int gap(int width) {
		int namesWidth = names.values().stream().mapToInt(draw::width).sum();
		int room = width - 2 * draw.pixels(SIDE_PADDING) - namesWidth;
		int gaps = Math.max(1, groups.size() - 1);
		return Math.max(draw.pixels(1), Math.min(draw.pixels(WIDEST_GAP), room / gaps));
	}

	private int colour(DropGroup group, double glided, boolean hovered) {
		int usual = hovered ? Palette.TAB_TEXT_HOVER : Palette.TAB_TEXT;
		if (group == chosen) return ColourMix.mix(Palette.TAB_TEXT, Palette.TAB_TEXT_CHOSEN, glided);
		return group == previous ? ColourMix.mix(Palette.TAB_TEXT_CHOSEN, usual, glided) : usual;
	}

	boolean click() {
		for (DropGroup group : groups) {
			if (!pointer.in(buttons.get(group))) continue;
			if (group != chosen) choose(group);
			return true;
		}
		return false;
	}

	private void choose(DropGroup group) {
		previous = chosen;
		chosen = group;
		glideFromLeft = lineLeft;
		glideFromWidth = lineWidth;
		glide.begin(clock.now());
	}
}
