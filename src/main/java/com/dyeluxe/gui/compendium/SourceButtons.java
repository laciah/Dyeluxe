package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.Dyes;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.render.ColourMix;

import java.util.ArrayList;
import java.util.List;

final class SourceButtons {
	private static final int TOP = 24;
	private static final int HEIGHT = 16;
	private static final int ROW_HEIGHT = 20;
	private static final int GAP = 4;
	private static final int SIDE_PADDING = 7;
	private static final int RIGHT_GAP = 4;
	private static final int CORNER_RADIUS = 4;
	private static final int TEXT_TOP = 4;
	private static final double DYE_IN_CHOSEN_BUTTON = 0.26;

	private record SourceButton(String source, Label label, HitBox area) {}

	private final Painter draw;
	private final Pointer pointer;
	private final Accent accent;
	private final DyeFilter filter;
	private final List<SourceButton> buttons = new ArrayList<>();
	private int bottom;
	private int version;

	SourceButtons(Painter draw, Pointer pointer, Accent accent, DyeFilter filter) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		this.filter = filter;
		for (String source : Dyes.groups()) buttons.add(new SourceButton(source, new Label(source), new HitBox()));
	}

	private void place() {
		WindowLayout window = draw.window();
		if (version == window.version()) return;
		version = window.version();
		int left = window.pageLeft();
		int right = window.contentRight() - draw.pixels(RIGHT_GAP);
		int buttonLeft = left;
		int buttonTop = window.pageTop() + draw.pixels(TOP);
		for (SourceButton button : buttons) {
			int width = draw.width(button.label()) + draw.pixels(2 * SIDE_PADDING);
			if (buttonLeft > left && buttonLeft + width > right) {
				buttonLeft = left;
				buttonTop += draw.pixels(ROW_HEIGHT);
			}
			button.area().set(buttonLeft, buttonTop, buttonLeft + width, buttonTop + draw.pixels(HEIGHT));
			buttonLeft += width + draw.pixels(GAP);
		}
		bottom = buttonTop + draw.pixels(HEIGHT);
	}

	int bottom() {
		place();
		return bottom;
	}

	void draw(boolean canHover) {
		place();
		for (SourceButton button : buttons) {
			HitBox area = button.area();
			boolean chosen = filter.isSource(button.source());
			int background = canHover && pointer.in(area) ? Palette.PILL_HOVER : Palette.PILL;
			if (chosen) background = ColourMix.mix(Palette.PILL, accent.line(), DYE_IN_CHOSEN_BUTTON);
			draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER_RADIUS), background);
			int textLeft = area.left() + draw.pixels(SIDE_PADDING);
			int textTop = area.top() + draw.pixels(TEXT_TOP);
			draw.text(button.label(), textLeft, textTop, chosen ? Palette.WHITE : Palette.TAB_TEXT, true);
		}
	}

	boolean click() {
		place();
		for (SourceButton button : buttons) {
			if (!pointer.in(button.area())) continue;
			filter.toggleSource(button.source());
			return true;
		}
		return false;
	}
}
