package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.Dyes;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.HoverGlow;
import com.dyeluxe.gui.motion.SwitchMotion;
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

	private record SourceButton(String source, Label label, HitBox area, HoverGlow glow, SwitchMotion motion) {
		SourceButton(String source) {
			this(source, new Label(source), new HitBox(), new HoverGlow(), new SwitchMotion());
		}
	}

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final Accent accent;
	private final DyeFilter filter;
	private final List<SourceButton> buttons = new ArrayList<>();
	private int bottom;
	private int version;

	SourceButtons(Painter draw, Pointer pointer, FrameClock clock, Accent accent, DyeFilter filter) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.accent = accent;
		this.filter = filter;
		for (String source : Dyes.groups()) buttons.add(new SourceButton(source));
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

	void draw(boolean isCurrentPage, boolean canHover) {
		place();
		int chosenBackground = ColourMix.mix(Palette.PILL, accent.line(), DYE_IN_CHOSEN_BUTTON);
		for (SourceButton button : buttons) {
			HitBox area = button.area();
			double glow = button.glow().follow(canHover && pointer.in(area), isCurrentPage, clock.seconds());
			double chosen = button.motion().follow(filter.isSource(button.source()), isCurrentPage, clock.seconds());
			int background = ColourMix.mix(ColourMix.mix(Palette.PILL, Palette.PILL_HOVER, glow), chosenBackground, chosen);
			draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER_RADIUS), background);
			int textLeft = area.left() + draw.pixels(SIDE_PADDING);
			int textTop = area.top() + draw.pixels(TEXT_TOP);
			draw.text(button.label(), textLeft, textTop, ColourMix.mix(Palette.TAB_TEXT, Palette.WHITE, chosen), true);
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
