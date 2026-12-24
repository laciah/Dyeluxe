package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.DyeCollection;
import com.dyeluxe.dye.DyeSources;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.TextWrap;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SmoothScroll;
import com.dyeluxe.gui.widget.Scrollbar;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

final class OddsText {
	private static final int LINE_HEIGHT = 11;
	private static final int PARAGRAPH_GAP = 6;
	private static final int SCROLL_STEP = 20;
	private static final int TEXT_ROW = 10;
	private static final int NARROWEST_TEXT = 20;
	private static final int SPACE_ON_RIGHT = 4;

	private record Line(FormattedCharSequence text, int top) {}

	private final Painter draw;
	private final FrameClock clock;
	private final SmoothScroll scroll = new SmoothScroll();
	private final List<Line> lines = new ArrayList<>();
	private int scale;
	private int height;
	private int scrollMax;

	private String dye;
	private int width;
	private int room;
	private int collectionVersion;
	private int windowVersion;

	OddsText(Painter draw, FrameClock clock) {
		this.draw = draw;
		this.clock = clock;
	}

	void jumpToTop() {
		scroll.jumpToTop();
	}

	void scrollBy(double amount) {
		scroll.moveBy(-(int) Math.round(amount * draw.pixels(SCROLL_STEP)), scrollMax);
	}

	void draw(String newDye, int left, int top, int right, int bottom, boolean isCurrentPage) {
		layOut(newDye, right - left, bottom - top);
		if (isCurrentPage) {
			scrollMax = Math.max(0, height - room);
			scroll.keepTargetWithin(scrollMax);
			scroll.follow(clock.seconds());
		}
		int textTop = top - scroll.pixels();
		draw.clip(left - draw.pixels(1), top, right, bottom);
		for (Line line : lines) {
			int lineTop = textTop + line.top();
			if (lineTop + TEXT_ROW * scale >= top && lineTop <= bottom) draw.scaledText(line.text(), left, lineTop, scale, Palette.WHITE, true);
		}
		draw.unclip();
		if (scrollMax > 0) Scrollbar.draw(draw, right, top, room, height, scroll.share(scrollMax));
	}

	private void layOut(String newDye, int newWidth, int newRoom) {
		int collection = DyeCollection.version();
		int window = draw.window().version();
		boolean sameSpace = newWidth == width && newRoom == room && window == windowVersion;
		if (sameSpace && newDye.equals(dye) && collection == collectionVersion) return;
		dye = newDye;
		width = newWidth;
		room = newRoom;
		collectionVersion = collection;
		windowVersion = window;
		place(draw.onePixel() + 1);
		if (height > room) place(draw.onePixel());
	}

	private void place(int newScale) {
		scale = newScale;
		lines.clear();
		int nextTop = 0;
		int fontWidth = Math.max(NARROWEST_TEXT, (width - draw.pixels(SPACE_ON_RIGHT)) / scale);
		for (DyeSources.Paragraph paragraph : DyeSources.paragraphs(dye)) {
			if (paragraph.spaceAbove()) nextTop += PARAGRAPH_GAP * scale;
			for (FormattedCharSequence line : TextWrap.wrap(draw.font(), paragraph.text(), fontWidth)) {
				lines.add(new Line(line, nextTop));
				nextTop += LINE_HEIGHT * scale;
			}
		}
		height = nextTop;
	}
}
