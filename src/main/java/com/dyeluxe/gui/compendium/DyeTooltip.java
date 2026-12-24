package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.DyeSources;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Colours;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.render.ColourMix;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

final class DyeTooltip {
	private static final int HEAD_SIZE = 24;
	private static final int HEAD_BOX = 28;
	private static final int TITLE_LEFT = 31;
	private static final int HEX_TOP = 13;
	private static final int TEXT_LINE = 10;
	private static final int GAP_UNDER_HEAD = 11;
	private static final int GAP_BETWEEN_LINES = 2;
	private static final int BLANK_LINE = 7;
	private static final int GAP_ABOVE_COUNT = 11;
	private static final int EDGE = 3;
	private static final int SIDE_PADDING = 12;
	private static final int TOP_PADDING = 10;
	private static final int BOTTOM_PADDING = 11;
	private static final int FROM_POINTER = 12;
	private static final int OUTSIDE = 3;
	private static final int SCREEN_GAP_LEFT = 4;
	private static final int SCREEN_GAP_BOTTOM = 3;
	private static final double DYE_IN_BORDER = 0.45;
	private static final double DYE_IN_BACKGROUND = 0.08;
	private static final int RGB_ONLY = 0xFFFFFF;

	private record Line(Component text, int top) {}

	private final Painter draw;
	private final Pointer pointer;
	private final Accent accent;
	private final DyeCounts counts;
	private final DyeHeadPainter heads;

	private DyeEntry builtFor;
	private int builtReads;
	private int builtAccent;
	private Component name;
	private Component hex;
	private final List<Line> lines = new ArrayList<>();
	private int textWidth;
	private int textHeight;

	DyeTooltip(Painter draw, Pointer pointer, Accent accent, DyeCounts counts, DyeHeadPainter heads) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		this.counts = counts;
		this.heads = heads;
	}

	private void build(DyeEntry dye) {
		int reads = counts.reads();
		if (dye == builtFor && reads == builtReads && accent.bright() == builtAccent) return;
		builtFor = dye;
		builtReads = reads;
		builtAccent = accent.bright();
		int colour = dye.textColour() & RGB_ONLY;
		name = Colours.tinted(dye.fullName().getString(), colour);
		hex = Colours.tinted(String.format("Hex #%06X", dye.colour() & RGB_ONLY), colour);
		placeLines(DyeSources.firstLines(dye.name()), countText(dye));
		Font font = draw.font();
		textWidth = TITLE_LEFT + Math.max(font.width(name), font.width(hex));
		for (Line line : lines) textWidth = Math.max(textWidth, font.width(line.text()));
	}

	private Component countText(DyeEntry dye) {
		DyeCount count = counts.of(dye);
		if (!count.known()) return null;
		int numberColour = count.some() ? accent.bright() : Palette.NUMBER;
		return Colours.tinted(DyeCount.caption(dye).text().getString(), Palette.TAB_TEXT & RGB_ONLY)
				.append(Colours.tinted(String.valueOf(count.amount()), numberColour & RGB_ONLY));
	}

	private void placeLines(List<Component> howToGet, Component count) {
		lines.clear();
		int nextTop = HEAD_SIZE + GAP_UNDER_HEAD;
		boolean afterBlank = true;
		for (Component text : howToGet) {
			boolean blank = text.getString().isBlank();
			if (blank) {
				nextTop += BLANK_LINE;
			} else {
				if (!afterBlank) nextTop += GAP_BETWEEN_LINES;
				lines.add(new Line(text, nextTop));
				nextTop += TEXT_LINE;
			}
			afterBlank = blank;
		}
		if (count != null) {
			if (!howToGet.isEmpty()) nextTop += GAP_ABOVE_COUNT;
			lines.add(new Line(count, nextTop));
			nextTop += TEXT_LINE;
		}
		textHeight = nextTop;
	}

	void draw(DyeEntry dye) {
		build(dye);
		int scale = scale();
		int width = (SIDE_PADDING + textWidth + SIDE_PADDING) * scale;
		int height = (TOP_PADDING + textHeight + BOTTOM_PADDING) * scale;
		int outside = OUTSIDE * scale;
		int left = left(width - 2 * outside + 2 * EDGE, scale) - outside;
		int top = Math.max(0, top(height - 2 * outside + 2 * EDGE, scale) - outside);
		drawBox(dye, left, top, left + width + 2 * EDGE, top + height + 2 * EDGE, outside);
		drawText(dye, left + EDGE + SIDE_PADDING * scale, top + EDGE + TOP_PADDING * scale, scale);
	}

	private int scale() {
		int guiScale = (int) Math.round(draw.window().guiScale());
		return Math.max(draw.onePixel(), Math.min(guiScale, draw.onePixel() + 1));
	}

	private int left(int width, int scale) {
		int pointerX = (int) Math.floor(pointer.mouseX() / scale) * scale;
		int rightOfPointer = pointerX + FROM_POINTER * scale;
		boolean fits = rightOfPointer + width <= draw.window().screenWidth();
		if (fits) return rightOfPointer;
		int leftOfPointer = pointerX - FROM_POINTER * scale - width;
		return Math.max(leftOfPointer, SCREEN_GAP_LEFT * scale);
	}

	private int top(int height, int scale) {
		int pointerY = (int) Math.floor(pointer.mouseY() / scale) * scale;
		int lowest = draw.window().screenHeight() - height - SCREEN_GAP_BOTTOM * scale;
		return Math.min(pointerY - FROM_POINTER * scale, lowest);
	}

	private void drawBox(DyeEntry dye, int left, int top, int right, int bottom, int radius) {
		int border = ColourMix.mix(Palette.BORDER, dye.textColour(), DYE_IN_BORDER);
		int background = ColourMix.mix(Palette.BACKGROUND, dye.textColour(), DYE_IN_BACKGROUND);
		int insideRadius = Math.max(0, radius - (EDGE - 1));
		draw.round(left, top, right, bottom, radius + 1, Palette.OUTLINE);
		draw.round(left + 1, top + 1, right - 1, bottom - 1, radius, border);
		draw.round(left + EDGE, top + EDGE, right - EDGE, bottom - EDGE, insideRadius, background);
	}

	private void drawText(DyeEntry dye, int left, int top, int scale) {
		int headMiddle = HEAD_SIZE / 2 * scale;
		heads.draw(dye.name(), false, left + headMiddle, top + headMiddle, HEAD_SIZE * scale, HEAD_BOX * scale, 0, null);
		int titleLeft = left + TITLE_LEFT * scale;
		draw.scaledText(name, titleLeft, top + scale, scale, Palette.WHITE, true);
		draw.scaledText(hex, titleLeft, top + HEX_TOP * scale, scale, Palette.WHITE, true);
		for (Line line : lines) draw.scaledText(line.text(), left, top + line.top() * scale, scale, Palette.WHITE, true);
	}
}
