package com.dyeluxe.gui.compendium;

import com.dyeluxe.aura.Auras;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.PixelIcons;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.page.InWorld;

final class DyePage {
	private static final int SMALL_BELOW_WIDTH = 500;
	private static final double ODDS_SHARE_OF_WIDTH = 0.56;
	private static final int COLUMN_GAP = 16;
	private static final int TITLE_TOP = 4;
	private static final int TITLE_LEFT = 24;
	private static final int LINE_TOP = 25;
	private static final int BACK_SIZE = 16;
	private static final int CORNER_RADIUS = 4;
	private static final int HEADING_HEIGHT = 14;
	private static final int PLAY_HEIGHT = 18;
	private static final int PLAY_TEXT_TOP = 5;
	private static final int GAP_UNDER_LINE = 12;
	private static final int GAP_UNDER_HEADING = 9;
	private static final int PLAY_WIDTH = 130;
	private static final int SMALL_GAP_UNDER_LINE = 9;
	private static final int SMALL_GAP_UNDER_HEADING = 6;
	private static final int SMALL_PLAY_WIDTH = 92;

	private final Painter draw;
	private final Pointer pointer;
	private final Accent accent;
	private final DyeCounts counts;
	private final OddsText odds;
	private final AuraPreview preview;
	private final HitBox back = new HitBox();
	private final HitBox play = new HitBox();
	private final Label howToGet = new Label("HOW TO GET");
	private final Label previewTitle = new Label("PREVIEW");
	private final Label playText = new Label("Play Aura");
	private final Label noPreview = new Label("Join a world first");

	DyePage(Painter draw, Pointer pointer, FrameClock clock, Accent accent, DyeCounts counts) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		this.counts = counts;
		odds = new OddsText(draw, clock);
		preview = new AuraPreview(draw, pointer);
	}

	void reset() {
		odds.jumpToTop();
		Auras.stopPreview();
	}

	void draw(DyeEntry dye, boolean isCurrentPage, boolean canHover) {
		WindowLayout window = draw.window();
		int left = window.pageLeft();
		int right = window.pageRight();
		int top = window.pageTop();
		int bottom = window.pageBottom();
		int lineTop = top + draw.pixels(LINE_TOP);
		drawTitleRow(dye, left, top, right, canHover);
		draw.fill(left, lineTop, right, lineTop + 1, Palette.RULE);

		boolean small = window.width() < draw.pixels(SMALL_BELOW_WIDTH);
		int gap = draw.pixels(COLUMN_GAP);
		int oddsRight = left + (int) Math.round((right - left - gap) * ODDS_SHARE_OF_WIDTH);
		int headingTop = lineTop + draw.pixels(small ? SMALL_GAP_UNDER_LINE : GAP_UNDER_LINE);
		int headingBottom = headingTop + draw.pixels(HEADING_HEIGHT);
		drawHeading(howToGet, left, headingTop, oddsRight);
		int oddsTop = headingBottom + draw.pixels(small ? SMALL_GAP_UNDER_HEADING : GAP_UNDER_HEADING);
		odds.draw(dye.name(), left, oddsTop, oddsRight, bottom, isCurrentPage);

		int previewLeft = oddsRight + gap;
		int playTop = bottom - draw.pixels(PLAY_HEIGHT);
		drawHeading(previewTitle, previewLeft, headingTop, right);
		if (!InWorld.now()) {
			drawNoPreview(previewLeft, headingBottom, right, bottom);
			return;
		}
		preview.draw(dye, previewLeft, lineTop + 1, right, bottom, headingBottom, playTop - headingBottom, isCurrentPage);
		if (Auras.has(dye.name())) {
			int playWidth = draw.pixels(small ? SMALL_PLAY_WIDTH : PLAY_WIDTH);
			int playLeft = previewLeft + (right - previewLeft - playWidth) / 2;
			drawPlayButton(playLeft, playTop, playLeft + playWidth, bottom, canHover);
		} else {
			play.clear();
		}
	}

	private void drawNoPreview(int left, int top, int right, int bottom) {
		play.clear();
		Label text = noPreview.fitted(draw, right - left);
		int textLeft = left + (right - left - draw.width(text)) / 2;
		int textTop = top + (bottom - top - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(text, textLeft, textTop, Palette.COUNT, true);
	}

	private void drawTitleRow(DyeEntry dye, int left, int top, int right, boolean canHover) {
		int textTop = top + draw.pixels(TITLE_TOP);
		drawBackButton(left, top, canHover);
		draw.text(dye.fullName(), left + draw.pixels(TITLE_LEFT), textTop, dye.textColour(), true);
		drawCount(dye, right, textTop);
	}

	private void drawBackButton(int left, int top, boolean canHover) {
		int size = draw.pixels(BACK_SIZE);
		back.set(left, top, left + size, top + size);
		boolean hovered = canHover && pointer.in(back);
		int background = hovered ? Palette.PILL_HOVER : Palette.PILL;
		draw.round(left, top, back.right(), back.bottom(), draw.pixels(CORNER_RADIUS), background);
		PixelIcons.back(draw, left, top, hovered ? Palette.ARROW_HOVER : Palette.ARROW);
	}

	private void drawCount(DyeEntry dye, int right, int textTop) {
		DyeCount count = counts.of(dye);
		if (!count.known()) return;
		Label caption = DyeCount.caption(dye);
		int numberLeft = right - draw.width(count.text());
		int captionLeft = numberLeft - draw.width(caption);
		draw.text(caption, captionLeft, textTop, Palette.TAB_TEXT, true);
		draw.text(count.text(), numberLeft, textTop, count.some() ? accent.bright() : Palette.NUMBER, true);
	}

	private void drawHeading(Label title, int left, int top, int right) {
		draw.text(title, left, top, Palette.NAME, true);
		int bottom = top + draw.pixels(HEADING_HEIGHT);
		draw.fill(left, bottom - draw.onePixel(), right, bottom, Palette.SECTION_LINE);
	}

	private void drawPlayButton(int left, int top, int right, int bottom, boolean canHover) {
		play.set(left, top, right, bottom);
		boolean hovered = canHover && pointer.in(play);
		draw.round(left, top, right, bottom, draw.pixels(CORNER_RADIUS), hovered ? Palette.PLAY_HOVER : Palette.PLAY);
		int textLeft = left + (right - left - draw.width(playText)) / 2;
		draw.text(playText, textLeft, top + draw.pixels(PLAY_TEXT_TOP), Palette.NAME, true);
	}

	void scrollBy(double amount) {
		odds.scrollBy(amount);
	}

	boolean overBack() {
		return pointer.in(back);
	}

	boolean overPlay() {
		return pointer.in(play);
	}
}
