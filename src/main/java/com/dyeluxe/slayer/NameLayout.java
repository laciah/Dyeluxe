package com.dyeluxe.slayer;

import com.dyeluxe.totem.ItemRow;
import com.dyeluxe.totem.TotemPop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

final class NameLayout {
	private static final float MIDDLE_OF_SCREEN = 0.5f;
	private static final int SCREEN_PIXELS_PER_SIZE = 288;
	private static final int LINE_HEIGHT = 9;
	private static final int EMPTY_PIXELS_UNDER_TEXT = 2;
	private static final int HEADING_HEIGHT = 10;
	private static final int HEADING_SHADOW = 1;
	private static final float LABEL_BIGGER_BY = 1.6f;
	private static final int GAP_ABOVE_ITEM = 4;
	private static final int SIDE_ROOM = 14;
	private static final int PADDING = 3;
	private static final int FADE_UNDER_TEXT = 8;
	private static final int WHITE = 0xFFFFFF;

	record Line(FormattedCharSequence text, int left, int top, int size, int colour) {}

	record Plate(int left, int top, int width, int height, int fade, List<Line> lines) {}

	private final Font font;
	private final ItemRow row;
	private final int screenWidth;
	private final int screenHeight;
	private final boolean onlyOneItem;
	private final float shrink;
	private final int headingSize;
	private final int bottom;
	private final List<Plate> plates = new ArrayList<>();

	NameLayout(Font font, List<SlayerPop> pops, ItemRow row, int screenWidth, int screenHeight) {
		this.font = font;
		this.row = row;
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		onlyOneItem = pops.size() == 1;
		shrink = row.shrink(screenWidth / (float) screenHeight);
		headingSize = findHeadingSize(pops);
		bottom = Math.round(screenHeight * (MIDDLE_OF_SCREEN - TotemPop.itemHeight() * shrink)) - GAP_ABOVE_ITEM * headingSize;
		for (int item = 0; item < pops.size(); item++) plates.add(plate(pops.get(item), item));
	}

	boolean fits(ItemRow nowRow, int nowWidth, int nowHeight) {
		return row == nowRow && screenWidth == nowWidth && screenHeight == nowHeight;
	}

	List<Plate> plates() {
		return plates;
	}

	private int findHeadingSize(List<SlayerPop> pops) {
		int size = Math.max(1, Math.round(screenHeight / (float) SCREEN_PIXELS_PER_SIZE));
		for (int item = 0; item < pops.size(); item++) {
			int biggestThatFits = (int) (roomFor(item) / (widestPart(pops.get(item)) + SIDE_ROOM));
			size = Math.max(1, Math.min(size, biggestThatFits));
		}
		return size;
	}

	private int widestPart(SlayerPop pop) {
		int widest = font.width(heading(pop));
		for (String word : pop.label().getString().split(" ")) widest = Math.max(widest, font.width(word));
		return widest;
	}

	private float roomFor(int item) {
		return onlyOneItem ? screenWidth : row.width(item) * shrink * screenHeight;
	}

	private static Component heading(SlayerPop pop) {
		return Component.literal(pop.shownTitle().text()).withStyle(ChatFormatting.BOLD);
	}

	private Plate plate(SlayerPop pop, int item) {
		Component heading = heading(pop);
		float room = roomFor(item);
		float textRoom = room - SIDE_ROOM * headingSize;
		int labelSize = labelSize(pop.label(), textRoom);
		List<FormattedCharSequence> labelLines = font.split(pop.label(), (int) (textRoom / labelSize));

		int textWidth = font.width(heading) * headingSize;
		for (FormattedCharSequence text : labelLines) textWidth = Math.max(textWidth, font.width(text) * labelSize);
		int width = Math.min(textWidth + 2 * SIDE_ROOM * headingSize, (int) room);
		int headingHeight = (HEADING_HEIGHT + HEADING_SHADOW) * headingSize;
		int labelHeight = (LINE_HEIGHT * labelLines.size() - EMPTY_PIXELS_UNDER_TEXT) * labelSize;
		int height = 2 * PADDING * headingSize + headingHeight + labelHeight;
		int top = Math.max(headingSize, bottom - height);
		int fade = Math.min(width / 2, (width - textWidth) / 2 + FADE_UNDER_TEXT * headingSize);

		float middle = screenWidth / 2f + row.middle(item) * shrink * screenHeight;
		int headingTop = top + PADDING * headingSize;
		int labelTop = headingTop + HEADING_HEIGHT * headingSize;
		int labelColour = labelColour(pop.drop());
		List<Line> lines = new ArrayList<>();
		lines.add(line(heading.getVisualOrderText(), middle, headingTop, headingSize, pop.shownTitle().colour()));
		for (int number = 0; number < labelLines.size(); number++) {
			int lineTop = labelTop + number * LINE_HEIGHT * labelSize;
			lines.add(line(labelLines.get(number), middle, lineTop, labelSize, labelColour));
		}
		return new Plate(Math.round(middle - width / 2f), top, width, height, fade, lines);
	}

	private int labelSize(Component label, float textRoom) {
		int bigger = Math.round(headingSize * LABEL_BIGGER_BY);
		boolean biggerFits = onlyOneItem && font.width(label) * bigger <= textRoom;
		return biggerFits ? bigger : headingSize;
	}

	private Line line(FormattedCharSequence text, float middle, int top, int size, int colour) {
		int visibleWidth = (font.width(text) - 1) * size;
		return new Line(text, Math.round(middle - visibleWidth / 2f), top, size, colour);
	}

	private static int labelColour(SlayerDrop drop) {
		TextColor colour = TextColor.fromLegacyFormat(drop.colour());
		return colour == null ? WHITE : colour.getValue();
	}
}
