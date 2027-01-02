package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.PixelIcons;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.render.ColourMix;
import net.minecraft.util.ARGB;

final class ListEnds {
	private static final int SIDE_GAP = 3;
	private static final int ARROW_ABOVE_BOTTOM = 6;
	private static final int ROOM_AROUND_ARROW = 3;
	private static final int ARROW_STRIP = 12;
	private static final int TOP_STRIP = 5;
	private static final int SCROLL_UNTIL_SOLID = 8;

	private final Painter draw;
	private final Pointer pointer;
	private final Accent accent;
	private final RowLook look;
	private final HitBox arrow = new HitBox();

	ListEnds(Painter draw, Pointer pointer, Accent accent, RowLook look) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		this.look = look;
	}

	void draw(HitBox view, double brightness, int hiddenAbove, int hiddenBelow) {
		int height = draw.pixels(look.height());
		double solidAfter = draw.pixels(SCROLL_UNTIL_SOLID);
		int left = view.left() + draw.pixels(SIDE_GAP);
		int right = view.right() - draw.pixels(SIDE_GAP);
		int topStripBottom = view.top() + draw.pixels(TOP_STRIP);
		int stripTop = view.bottom() - draw.pixels(ARROW_STRIP);
		int background = ColourMix.mix(Palette.BACKGROUND, Palette.PILL, brightness);
		int invisible = ARGB.transparent(background);
		double before = draw.fade();
		double fullFade = before / brightness;

		draw.setFade(fullFade * Math.min(1, hiddenAbove / solidAfter));
		draw.fill(left, view.top(), right, topStripBottom, background);
		draw.gradient(left, topStripBottom, right, topStripBottom + height, background, invisible);

		double shownBelow = Math.min(1, hiddenBelow / solidAfter);
		draw.setFade(fullFade * shownBelow);
		draw.gradient(left, stripTop - height, right, stripTop, invisible, background);
		draw.fill(left, stripTop, right, view.bottom(), background);

		draw.setFade(before * shownBelow);
		arrow.clear();
		if (hiddenBelow > 0) drawArrow((left + right) / 2, view.bottom() - draw.pixels(ARROW_ABOVE_BOTTOM));
		draw.setFade(before);
	}

	private void drawArrow(int middle, int bottom) {
		int left = middle - draw.pixels(PixelIcons.DOWN_WIDTH) / 2;
		int top = bottom - draw.pixels(PixelIcons.DOWN_HEIGHT);
		PixelIcons.down(draw, left, top, accent.bright());
		int room = draw.pixels(ROOM_AROUND_ARROW);
		arrow.set(left - room, top - room, left + draw.pixels(PixelIcons.DOWN_WIDTH) + room, bottom + room);
	}

	boolean onArrow() {
		return pointer.in(arrow);
	}
}
