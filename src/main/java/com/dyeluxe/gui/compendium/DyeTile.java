package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.render.ColourMix;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

final class DyeTile {
	static final int PADDING = 6;

	private static final int HEAD_SIZE = 46;
	private static final int PICTURE_HEIGHT = 60;
	private static final int NAME_HEIGHT = 18;
	private static final int NAME_LINE = 10;
	private static final int CORNER_RADIUS = 3;
	private static final double BOB_HEIGHT = 3.27;
	private static final double DYE_IN_STRIP = 0.16;
	private static final double DYE_IN_LINE = 0.60;
	private static final int FADED_NAME_OPACITY = 0x73;

	private final Painter draw;
	private final DyeHeadPainter heads;

	DyeTile(Painter draw, DyeHeadPainter heads) {
		this.draw = draw;
		this.heads = heads;
	}

	int height(int nameLines) {
		return 2 + draw.pixels(PICTURE_HEIGHT) + lineHeight() + nameHeight(nameLines);
	}

	private int lineHeight() {
		return draw.onePixel() + 1;
	}

	private int nameHeight(int nameLines) {
		return draw.pixels(NAME_HEIGHT + NAME_LINE * (nameLines - 1));
	}

	void draw(DyeEntry dye, DyeCount count, List<FormattedCharSequence> name, HeadSpin spin, boolean hovered,
			int left, int top, int right, int bottom) {
		int nameLines = Math.max(1, name.size());
		int stripTop = bottom - 1 - lineHeight() - nameHeight(nameLines);
		int radius = draw.pixels(CORNER_RADIUS);
		draw.framed(left, top, right, bottom, radius, Palette.TILE_EDGE, Palette.TILE);
		if (hovered) draw.roundTop(left + 1, top + 1, right - 1, stripTop, radius - 1, Palette.ART_HOVER);
		int centreX = left + (right - left) / 2;
		int centreY = top + 1 + (stripTop - top - 1) / 2;
		drawHead(dye, count.none(), spin, centreX, centreY);
		drawStrip(dye, count.none(), left + 1, stripTop, right - 1, bottom - 1);

		int textTop = stripTop + lineHeight();
		int textRoom = nameHeight(nameLines);
		drawName(dye, count.none(), name, left + 1 + draw.pixels(PADDING), textTop, textRoom);
		if (count.known()) drawCount(count, right - 1 - draw.pixels(PADDING), textTop, textRoom);
	}

	private void drawHead(DyeEntry dye, boolean notFound, HeadSpin spin, int centreX, int centreY) {
		double turn = spin == null ? 0 : spin.turn();
		double bob = spin == null ? 0 : spin.bob(draw.pixels(BOB_HEIGHT));
		int size = draw.pixels(HEAD_SIZE);
		int box = draw.pixels(PICTURE_HEIGHT);
		heads.draw(dye.name(), notFound, centreX, centreY - bob, size, box, turn, draw.clipped());
	}

	private void drawStrip(DyeEntry dye, boolean notFound, int left, int top, int right, int bottom) {
		int strip = notFound ? Palette.STRIP : ColourMix.mix(Palette.STRIP, dye.textColour(), DYE_IN_STRIP);
		int line = notFound ? Palette.STRIP_LINE_GONE : ColourMix.mix(Palette.STRIP_LINE, dye.textColour(), DYE_IN_LINE);
		draw.roundBottom(left, top, right, bottom, draw.pixels(CORNER_RADIUS) - 1, strip);
		draw.fill(left, top, right, top + lineHeight(), line);
	}

	private void drawName(DyeEntry dye, boolean notFound, List<FormattedCharSequence> name, int left, int top, int room) {
		int nameLines = Math.max(1, name.size());
		int textHeight = draw.pixels(Painter.TEXT_HEIGHT + NAME_LINE * (nameLines - 1));
		int nameTop = top + (room - textHeight) / 2;
		int colour = notFound ? ARGB.color(FADED_NAME_OPACITY, dye.textColour()) : dye.textColour();
		for (int line = 0; line < name.size(); line++) {
			draw.text(name.get(line), left, nameTop + line * draw.pixels(NAME_LINE), colour, true);
		}
	}

	private void drawCount(DyeCount count, int right, int top, int room) {
		int left = right - draw.width(count.text());
		int numberTop = top + (room - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		draw.text(count.text(), left, numberTop, count.none() ? Palette.NUMBER_GONE : Palette.NUMBER, true);
	}
}
