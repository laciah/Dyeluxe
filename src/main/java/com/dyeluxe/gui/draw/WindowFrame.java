package com.dyeluxe.gui.draw;

import com.dyeluxe.gui.draw.RoundedShapes.Corners;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.OpeningAnimation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class WindowFrame {
	private static final int CORNER_RADIUS = 10;
	private static final int EDGE = 2;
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
		layer(0, left - 2, top - 2, right + 2, bottom + 2, Corners.ALL, Palette.OUTLINE);
		layer(1, left - 1, top - 1, right + 1, bottom + 1, Corners.ALL, Palette.BORDER);
		layer(EDGE, left, top, right, bottom, Corners.ALL, Palette.BACKGROUND);
		layer(EDGE, left, top, right, headerBottom, Corners.TOP, Palette.HEADER);
		layer(EDGE, left, window.sidebarTop(), sidebarRight, bottom, LEFT_BOTTOM, Palette.HEADER);
		draw.fill(sidebarRight, window.sidebarTop(), sidebarRight + 1, bottom, Palette.SIDEBAR_EDGE);
		draw.setFade(1);
		drawAccentLine(left, headerBottom, right);
	}

	private void layer(int inset, int left, int top, int right, int bottom, Corners rounded, int original) {
		GuiGraphicsExtractor graphics = draw.graphics();
		WindowLayout window = draw.window();
		int frameLeft = window.left() - EDGE;
		int frameTop = window.top() - EDGE;
		int frameRight = window.right() + EDGE;
		int frameBottom = window.bottom() + EDGE;
		int corner = draw.pixels(CORNER_RADIUS) + 1;
		int colour = draw.faded(original);
		Identifier texture = CornerTextures.squircle(corner, inset);
		RoundedShapes.drawCorners(graphics, texture, frameLeft, frameTop, frameRight, frameBottom, corner, rounded, colour);

		boolean roundTop = rounded.topLeft();
		boolean roundBottom = rounded.bottomLeft() || rounded.bottomRight();
		int middleTop = roundTop ? frameTop + corner : top;
		int middleBottom = roundBottom ? frameBottom - corner : bottom;
		if (roundTop) graphics.fill(frameLeft + corner, top, frameRight - corner, middleTop, colour);
		graphics.fill(left, Math.max(top, middleTop), right, Math.min(bottom, middleBottom), colour);
		if (roundBottom) {
			int bottomRowLeft = rounded.bottomLeft() ? frameLeft + corner : left;
			int bottomRowRight = rounded.bottomRight() ? frameRight - corner : right;
			graphics.fill(bottomRowLeft, middleBottom, bottomRowRight, bottom, colour);
		}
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
