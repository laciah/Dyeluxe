package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SmoothScroll;
import com.dyeluxe.gui.widget.Scrollbar;
import com.dyeluxe.rare.PickableDrop;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class DropList {
	private static final int PADDING = 3;
	private static final int MOST_COLUMNS = 2;
	private static final int SCROLLBAR_ROOM = 5;
	private static final int SCROLLBAR_GAP = 2;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final RowLook look;
	private final int narrowestColumn;
	private final DropRowPainter painter;
	private final ListEnds ends;
	private final Map<PickableDrop, DropRow> rows = new HashMap<>();
	private final SmoothScroll scroll = new SmoothScroll();
	private final HitBox view = new HitBox();
	private final HitBox rowArea = new HitBox();

	private List<? extends PickableDrop> drops = List.of();
	private int columns = 1;
	private int columnWidth;
	private int scrollMax;

	DropList(Painter draw, Pointer pointer, FrameClock clock, Accent accent, RowLook look, int narrowestColumn) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.look = look;
		this.narrowestColumn = narrowestColumn;
		painter = new DropRowPainter(draw, clock, accent, look);
		ends = new ListEnds(draw, pointer, accent, look);
	}

	boolean showsOther(List<? extends PickableDrop> newDrops) {
		return !drops.isEmpty() && !drops.equals(newDrops);
	}

	void clear() {
		show(List.of());
	}

	void show(List<? extends PickableDrop> newDrops) {
		if (newDrops.equals(drops)) return;
		drops = newDrops;
		scroll.jumpToTop();
	}

	void draw(int left, int top, int right, int bottom, double brightness, boolean canHover, boolean isCurrentPage) {
		view.set(left, top, right, bottom);
		int padding = draw.pixels(PADDING);
		int roomAcross = right - left - 2 * padding;
		columns = Math.max(1, Math.min(MOST_COLUMNS, roomAcross / draw.pixels(narrowestColumn)));
		int contentHeight = Math.ceilDiv(drops.size(), columns) * draw.pixels(look.height()) + 2 * padding;
		scrollMax = Math.max(0, contentHeight - (bottom - top));
		int scrollbarRoom = scrollMax > 0 ? draw.pixels(SCROLLBAR_ROOM) : 0;
		columnWidth = (roomAcross - scrollbarRoom) / columns;
		scroll.keepTargetWithin(scrollMax);
		scroll.keepShownWithin(scrollMax);
		if (isCurrentPage) scroll.follow(clock.seconds());

		draw.clipInside(left, top, right, bottom);
		PickableDrop hovered = canHover ? underPointer() : null;
		for (int index = 0; index < drops.size(); index++) {
			placeRow(index);
			boolean visible = rowArea.top() < bottom && rowArea.bottom() > top;
			PickableDrop drop = drops.get(index);
			if (visible) painter.draw(rows.computeIfAbsent(drop, DropRow::new), rowArea, drop == hovered, isCurrentPage);
		}
		if (scrollMax > 0) {
			ends.draw(view, brightness, scroll.pixels(), scrollMax - scroll.pixels());
			int barRight = right - draw.pixels(SCROLLBAR_GAP);
			int barTop = top + padding;
			int barHeight = bottom - top - 2 * padding;
			Scrollbar.draw(draw, barRight, barTop, barHeight, contentHeight, scroll.share(scrollMax));
		}
		draw.unclip();
	}

	private void placeRow(int index) {
		int left = view.left() + draw.pixels(PADDING) + index % columns * columnWidth;
		int top = view.top() + draw.pixels(PADDING) + index / columns * draw.pixels(look.height()) - scroll.pixels();
		rowArea.set(left, top, left + columnWidth, top + draw.pixels(look.height()));
	}

	private PickableDrop underPointer() {
		if (!pointer.in(view) || onArrow()) return null;
		for (int index = 0; index < drops.size(); index++) {
			placeRow(index);
			if (pointer.in(rowArea)) return drops.get(index);
		}
		return null;
	}

	private boolean onArrow() {
		return scrollMax > 0 && ends.onArrow();
	}

	void click() {
		if (onArrow()) {
			scroll.moveBy(draw.pixels(look.height()), scrollMax);
			return;
		}
		PickableDrop drop = underPointer();
		if (drop != null) PickableDrop.setAnimated(List.of(drop), !drop.animated());
	}

	boolean scroll(double amount) {
		int distance = -(int) Math.round(amount * draw.pixels(look.height()));
		if (!pointer.in(view) || !scroll.canMoveBy(distance, scrollMax)) return false;
		scroll.moveBy(distance, scrollMax);
		return true;
	}
}
