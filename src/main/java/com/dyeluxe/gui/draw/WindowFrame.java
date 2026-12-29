package com.dyeluxe.gui.draw;

import com.dyeluxe.gui.draw.RoundedShapes.Corners;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.OpeningAnimation;

public final class WindowFrame {
	private static final int CORNER_RADIUS = 10;
	private static final int LINE = 2;
	private static final int ACCENT_LINE = 2;
	private static final Corners LEFT_BOTTOM = new Corners(false, false, true, false);

	private final Painter draw;
	private final OpeningAnimation opening;
	private final Accent accent;

	public WindowFrame(Painter draw, OpeningAnimation opening, Accent accent) {
		this.draw = draw;
		this.opening = opening;
		this.accent = accent;
	}

	public void draw() {
		WindowLayout window = draw.window();
		int left = window.left();
		int top = window.top();
		int right = window.right();
		int bottom = window.bottom();
		int headerBottom = top + draw.pixels(WindowLayout.HEADER_HEIGHT);
		int sidebarRight = window.sidebarRight();

		draw.setFade(opening.window());
		layer(0, left - LINE, top - LINE, right + LINE, bottom + LINE, Corners.ALL, Palette.WINDOW_LINE);
		layer(LINE, left, top, right, bottom, Corners.ALL, Palette.BACKGROUND);
		layer(LINE, left, top, right, headerBottom, Corners.TOP, Palette.HEADER);
		layer(LINE, left, window.sidebarTop(), sidebarRight, bottom, LEFT_BOTTOM, Palette.HEADER);
		draw.fill(sidebarRight, window.sidebarTop(), sidebarRight + 1, bottom, Palette.SIDEBAR_EDGE);
		draw.setFade(1);
		drawAccentLine(left, headerBottom, right);
	}

	private void layer(int inset, int left, int top, int right, int bottom, Corners rounded, int original) {
		WindowLayout window = draw.window();
		int frameLeft = window.left() - LINE;
		int frameTop = window.top() - LINE;
		int frameRight = window.right() + LINE;
		int frameBottom = window.bottom() + LINE;
		int corner = draw.pixels(CORNER_RADIUS) + 1;
		int colour = draw.faded(original);
		ShapeBuilder shape = new ShapeBuilder(corner);
		shape.corners(frameLeft, frameTop, frameRight, frameBottom, rounded);

		boolean roundTop = rounded.topLeft();
		boolean roundBottom = rounded.bottomLeft() || rounded.bottomRight();
		int middleTop = roundTop ? frameTop + corner : top;
		int middleBottom = roundBottom ? frameBottom - corner : bottom;
		if (roundTop) shape.solid(frameLeft + corner, top, frameRight - corner, middleTop);
		shape.solid(left, Math.max(top, middleTop), right, Math.min(bottom, middleBottom));
		if (roundBottom) {
			int bottomRowLeft = rounded.bottomLeft() ? frameLeft + corner : left;
			int bottomRowRight = rounded.bottomRight() ? frameRight - corner : right;
			shape.solid(bottomRowLeft, middleBottom, bottomRowRight, bottom);
		}
		shape.draw(draw.graphics(), null, CornerTextures.squircle(corner, inset), colour);
	}

	private void drawAccentLine(int left, int lineTop, int right) {
		int lineLeft = left;
		int lineRight = right;
		if (opening.running()) {
			int middle = (left + right) / 2;
			int halfLength = (int) Math.round((right - left) / 2.0 * opening.line());
			if (halfLength <= 0) return;
			lineLeft = Math.max(left, middle - halfLength);
			lineRight = Math.min(right, middle + halfLength);
		}
		draw.fill(lineLeft, lineTop, lineRight, lineTop + draw.pixels(ACCENT_LINE), accent.line());
	}
}
