package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.PixelIcons;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SmoothScroll;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.gui.widget.Scrollbar;
import com.dyeluxe.gui.widget.SwitchPainter;
import com.dyeluxe.gui.widget.SwitchSize;
import com.dyeluxe.render.ColourMix;
import com.dyeluxe.slayer.SlayerBoss;
import com.dyeluxe.slayer.SlayerDrop;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class DropList {
	private static final int CORNER = 4;
	private static final int HEADER_HEIGHT = 22;
	private static final int HEADER_TEXT_TOP = 7;
	private static final int HEADER_SWITCH_TOP = 6;
	private static final int DIVIDER = 1;
	private static final int ROW_HEIGHT = 20;
	private static final int ROW_TEXT_TOP = 6;
	private static final int ROW_SWITCH_TOP = 5;
	private static final int ICON_TOP = 2;
	private static final int SIDE_PADDING = 6;
	private static final int GAP = 6;
	private static final int RIGHT_PADDING = 8;
	private static final int ARROW_RIGHT = 15;
	private static final int ARROW_TOP = 9;
	private static final int SCROLLBAR_GAP = 2;
	private static final double SWITCHED_OFF = 0.45;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final SwitchPainter switches;
	private final Map<SlayerBoss, List<DropRow>> rows = new EnumMap<>(SlayerBoss.class);
	private final Label title = new Label("Drops");
	private final Label all = new Label("All");
	private final SwitchMotion allMotion = new SwitchMotion();
	private final SmoothScroll scroll = new SmoothScroll();
	private final HitBox header = new HitBox();
	private final HitBox allSwitch = new HitBox();
	private final HitBox list = new HitBox();

	private SlayerBoss boss;
	private boolean folded;
	private int scrollMax;
	private int counted = -1;
	private Label count;

	DropList(Painter draw, Pointer pointer, FrameClock clock, Accent accent) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		switches = new SwitchPainter(draw, accent, SwitchSize.SMALL);
	}

	void restart() {
		rows.clear();
		folded = false;
		scroll.jumpToTop();
	}

	private List<DropRow> rows() {
		return rows.computeIfAbsent(boss, chosen -> chosen.drops().stream().map(DropRow::new).toList());
	}

	private int animated() {
		return (int) rows().stream().filter(row -> row.drop.animated()).count();
	}

	private boolean allAnimated() {
		return animated() == rows().size();
	}

	void draw(SlayerBoss chosen, int left, int top, int right, int bottom, boolean canHover) {
		if (chosen != boss) {
			boss = chosen;
			counted = -1;
			scroll.jumpToTop();
		}
		int headerBottom = top + draw.pixels(HEADER_HEIGHT);
		header.set(left, top, right, headerBottom);
		int boxBottom = folded ? headerBottom : bottom;
		draw.round(left, top, right, boxBottom, draw.pixels(CORNER), Palette.PILL);
		if (folded) list.clear();
		else drawList(left, headerBottom + draw.pixels(DIVIDER), right, bottom, canHover);
		drawHeader(canHover);
	}

	private void drawHeader(boolean canHover) {
		int left = header.left();
		int top = header.top();
		int right = header.right();
		int bottom = header.bottom();
		int radius = draw.pixels(CORNER);
		int background = canHover && pointer.in(header) ? Palette.PILL_HOVER : Palette.PILL;
		if (folded) {
			draw.round(left, top, right, bottom, radius, background);
		} else {
			draw.roundTop(left, top, right, bottom, radius, background);
			draw.fill(left, bottom, right, bottom + draw.pixels(DIVIDER), Palette.BORDER);
		}

		int textTop = top + draw.pixels(HEADER_TEXT_TOP);
		int titleLeft = left + draw.pixels(SIDE_PADDING);
		draw.text(title, titleLeft, textTop, Palette.NAME, true);
		draw.text(count(), titleLeft + draw.width(title) + draw.pixels(GAP), textTop, Palette.TAB_TEXT, true);

		int arrowLeft = right - draw.pixels(ARROW_RIGHT);
		PixelIcons.arrow(draw, arrowLeft, top + draw.pixels(ARROW_TOP), !folded, Palette.ARROW);
		int switchLeft = arrowLeft - draw.pixels(GAP) - switches.width();
		double shown = allMotion.follow(allAnimated(), true, clock.seconds());
		switches.draw(switchLeft, top + draw.pixels(HEADER_SWITCH_TOP), shown, 1);
		int allLeft = switchLeft - draw.pixels(GAP) - draw.width(all);
		draw.text(all, allLeft, textTop, Palette.TAB_TEXT, true);
		allSwitch.set(allLeft, top, switchLeft + switches.width(), bottom);
	}

	private Label count() {
		int now = animated();
		if (now != counted) {
			counted = now;
			count = new Label(now + "/" + rows().size());
		}
		return count;
	}

	private void drawList(int left, int top, int right, int bottom, boolean canHover) {
		int contentHeight = rows().size() * draw.pixels(ROW_HEIGHT);
		int height = bottom - top;
		scrollMax = Math.max(0, contentHeight - height);
		scroll.keepTargetWithin(scrollMax);
		scroll.keepShownWithin(scrollMax);
		scroll.follow(clock.seconds());
		list.set(left, top, right, bottom);

		draw.clipInside(left, top, right, bottom);
		DropRow hovered = canHover ? underPointer() : null;
		for (int index = 0; index < rows().size(); index++) {
			int rowTop = rowTop(index);
			boolean visible = rowTop < bottom && rowTop + draw.pixels(ROW_HEIGHT) > top;
			DropRow row = rows().get(index);
			if (visible) drawRow(row, left, rowTop, right, row == hovered);
		}
		draw.unclip();
		if (scrollMax > 0) {
			int barRight = right - draw.pixels(SCROLLBAR_GAP);
			Scrollbar.draw(draw, barRight, top, height, contentHeight, scroll.share(scrollMax));
		}
	}

	private int rowTop(int index) {
		return list.top() + index * draw.pixels(ROW_HEIGHT) - scroll.pixels();
	}

	private void drawRow(DropRow row, int left, int top, int right, boolean hovered) {
		double glow = row.glow.follow(hovered, true, clock.seconds());
		if (glow > 0) {
			draw.fill(left, top, right, top + draw.pixels(ROW_HEIGHT), ColourMix.mix(Palette.PILL, Palette.PILL_HOVER, glow));
		}
		double on = row.motion.follow(row.drop.animated(), true, clock.seconds());
		int switchLeft = right - draw.pixels(RIGHT_PADDING) - switches.width();
		switches.draw(switchLeft, top + draw.pixels(ROW_SWITCH_TOP), on, 1);

		double before = draw.fade();
		draw.setFade(before * (SWITCHED_OFF + (1 - SWITCHED_OFF) * on));
		int iconLeft = left + draw.pixels(SIDE_PADDING);
		row.icon.draw(draw, iconLeft, top + draw.pixels(ICON_TOP));
		int textLeft = iconLeft + draw.pixels(DropIcon.SIZE + GAP);
		Label name = row.name.fitted(draw, switchLeft - draw.pixels(GAP) - textLeft);
		draw.text(name, textLeft, top + draw.pixels(ROW_TEXT_TOP), Palette.WHITE, true);
		draw.setFade(before);
	}

	private DropRow underPointer() {
		if (!pointer.in(list)) return null;
		for (int index = 0; index < rows().size(); index++) {
			int top = rowTop(index);
			if (pointer.between(top, top + draw.pixels(ROW_HEIGHT))) return rows().get(index);
		}
		return null;
	}

	void click() {
		if (pointer.in(allSwitch)) {
			SlayerDrop.setAnimated(rows().stream().map(row -> row.drop).toList(), !allAnimated());
		} else if (pointer.in(header)) {
			folded = !folded;
		} else {
			DropRow row = underPointer();
			if (row != null) SlayerDrop.setAnimated(List.of(row.drop), !row.drop.animated());
		}
	}

	void scroll(double amount) {
		if (!folded) scroll.moveBy(-(int) Math.round(amount * draw.pixels(ROW_HEIGHT)), scrollMax);
	}
}
