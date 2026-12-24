package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.WrappedText;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.render.Easing;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

final class OptionHint {
	private static final int TEXT_WIDTH = 200;
	private static final int TEXT_LINE = 12;
	private static final int SIDE_PADDING = 9;
	private static final int TOP_PADDING = 8;
	private static final int TOP_AND_BOTTOM_PADDING = 12;
	private static final int BORDER = 1;
	private static final int CORNER_RADIUS = 4;
	private static final int RIGHT_OF_POINTER = 4;
	private static final int UNDER_POINTER = 5;
	private static final int ABOVE_POINTER = 3;
	private static final int SCREEN_GAP = 4;
	private static final double FADE_SPEED = 18;
	private static final double TOO_FAINT = 0.02;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final WrappedText wrapped = new WrappedText();
	private Component text;
	private double shown;

	OptionHint(Painter draw, Pointer pointer, FrameClock clock) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
	}

	void hide() {
		shown = 0;
	}

	void draw(Option hovered) {
		if (hovered != null) text = hovered.hint();
		double wanted = hovered != null ? 1 : 0;
		shown += (wanted - shown) * Easing.follow(clock.seconds(), FADE_SPEED);
		if (text == null || shown < TOO_FAINT) return;

		List<FormattedCharSequence> lines = wrapped.lines(draw, text, TEXT_WIDTH);
		int width = wrapped.widest() * draw.onePixel() + draw.pixels(2 * SIDE_PADDING) + 2 * BORDER;
		int height = lines.size() * draw.pixels(TEXT_LINE) + draw.pixels(TOP_AND_BOTTOM_PADDING) + 2 * BORDER;
		draw.graphics().nextStratum();
		draw.setFade(shown);
		drawBox(lines, left(width), top(height), width, height);
		draw.setFade(1);
	}

	private int left(int width) {
		int gap = draw.pixels(SCREEN_GAP);
		int rightOfPointer = (int) pointer.mouseX() + draw.pixels(RIGHT_OF_POINTER);
		int mostRight = draw.window().screenWidth() - gap - width;
		return rightOfPointer > mostRight ? Math.max(gap, mostRight) : rightOfPointer;
	}

	private int top(int height) {
		int gap = draw.pixels(SCREEN_GAP);
		int underPointer = (int) pointer.mouseY() + draw.pixels(UNDER_POINTER);
		boolean fitsUnder = underPointer + height <= draw.window().screenHeight() - gap;
		if (fitsUnder) return underPointer;
		return Math.max(gap, (int) pointer.mouseY() - draw.pixels(ABOVE_POINTER) - height);
	}

	private void drawBox(List<FormattedCharSequence> lines, int left, int top, int width, int height) {
		int right = left + width;
		int bottom = top + height;
		int radius = draw.pixels(CORNER_RADIUS);
		draw.round(left - 1, top - 1, right + 1, bottom + 1, radius + 1, Palette.OUTLINE);
		draw.framed(left, top, right, bottom, radius, Palette.PANEL_LINE, Palette.PANEL);
		int textLeft = left + BORDER + draw.pixels(SIDE_PADDING);
		int textTop = top + BORDER + draw.pixels(TOP_PADDING);
		for (int line = 0; line < lines.size(); line++) {
			draw.text(lines.get(line), textLeft, textTop + line * draw.pixels(TEXT_LINE), Palette.ROW_TEXT, true);
		}
	}
}
