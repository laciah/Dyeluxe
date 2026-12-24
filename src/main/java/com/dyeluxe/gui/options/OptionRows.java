package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.gui.widget.PillButton;
import com.dyeluxe.gui.widget.SwitchPainter;
import com.dyeluxe.gui.widget.SwitchSize;
import com.dyeluxe.render.ColourMix;

import java.util.List;

final class OptionRows {
	static final int SIDE_PADDING = 4;
	private static final int TITLE_HEIGHT = 16;
	private static final int ROW_HEIGHT = 26;
	private static final int GAP_BEFORE_CONTROL = 8;
	private static final int CONTROL_TOP = 4;
	private static final int SWITCH_TOP = 2;
	private static final int NAME_TOP = 5;
	private static final int GLOW_CORNER = 3;
	private static final int BUTTON_TOP = 1;
	private static final double GREYED_OUT = 0.32;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final Accent accent;
	private final OpenPopup popup;
	private final SwitchPainter switches;
	private final PillButton buttons;
	private Option hovered;

	OptionRows(Painter draw, Pointer pointer, FrameClock clock, Accent accent, OpenPopup popup) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.accent = accent;
		this.popup = popup;
		switches = new SwitchPainter(draw, accent, SwitchSize.NORMAL);
		buttons = new PillButton(draw);
	}

	Option hovered() {
		return hovered;
	}

	void forgetHovered() {
		hovered = null;
	}

	int height(OptionGroup group) {
		return draw.pixels(TITLE_HEIGHT + ROW_HEIGHT * group.options().size());
	}

	int widest(List<OptionGroup> groups) {
		int widest = 0;
		for (OptionGroup group : groups) {
			for (Option option : group.options()) {
				int width = draw.width(option.name()) + draw.pixels(GAP_BEFORE_CONTROL) + controlWidth(option);
				widest = Math.max(widest, width);
			}
		}
		return widest;
	}

	private int controlWidth(Option option) {
		return switch (option) {
			case SwitchOption switchOption -> switches.width();
			case ButtonOption buttonOption -> buttons.width(buttonOption.button);
			case DropdownOption dropdownOption -> dropdownOption.dropdown.width();
		};
	}

	boolean inView() {
		WindowLayout window = draw.window();
		return pointer.between(window.pageTop(), window.pageBottom());
	}

	boolean canHover(int left, int right, boolean isCurrentPage) {
		WindowLayout window = draw.window();
		return isCurrentPage && !popup.any() && pointer.in(left, window.pageTop(), right, window.pageBottom());
	}

	void draw(OptionGroup group, int left, int right, int top, boolean isCurrentPage) {
		draw.text(group.title(), left, top, accent.title(), true);
		top += draw.pixels(TITLE_HEIGHT);
		boolean canHover = canHover(left - draw.pixels(SIDE_PADDING), right + draw.pixels(SIDE_PADDING), isCurrentPage);
		for (Option option : group.options()) {
			drawRow(option, left, right, top, canHover, isCurrentPage);
			top += draw.pixels(ROW_HEIGHT);
		}
	}

	private void drawRow(Option option, int left, int right, int top, boolean canHover, boolean isCurrentPage) {
		int rowLeft = left - draw.pixels(SIDE_PADDING);
		int rowRight = right + draw.pixels(SIDE_PADDING);
		int bottom = top + draw.pixels(ROW_HEIGHT);
		int controlTop = top + draw.pixels(CONTROL_TOP);
		boolean over = canHover && pointer.in(rowLeft, top, rowRight, bottom);
		if (over) hovered = option;
		double glow = option.glow.follow(over && option.usable(), isCurrentPage, clock.seconds());
		if (glow > 0) {
			int glowColour = ColourMix.mix(Palette.BACKGROUND, Palette.ROW_HOVER, glow);
			draw.round(rowLeft, top, rowRight, bottom, draw.pixels(GLOW_CORNER), glowColour);
		}

		double awake = option.wakingUp.follow(option.usable(), isCurrentPage, clock.seconds());
		double before = draw.fade();
		draw.setFade(before * (GREYED_OUT + (1 - GREYED_OUT) * awake));
		draw.text(option.name(), left, controlTop + draw.pixels(NAME_TOP), Palette.NAME, true);
		switch (option) {
			case SwitchOption switchOption -> {
				double switched = switchOption.motion.follow(switchOption.on(), isCurrentPage, clock.seconds());
				switches.draw(right - switches.width(), controlTop + draw.pixels(SWITCH_TOP), switched, awake);
				if (isCurrentPage) switchOption.row.set(rowLeft, top, rowRight, bottom);
			}
			case ButtonOption buttonOption -> {
				int buttonLeft = right - buttons.width(buttonOption.button);
				int buttonTop = controlTop + draw.pixels(BUTTON_TOP);
				buttons.draw(buttonOption.button, buttonLeft, buttonTop, glow);
				if (isCurrentPage) buttonOption.row.set(rowLeft, top, rowRight, bottom);
			}
			case DropdownOption dropdownOption -> {
				dropdownOption.dropdown.drawButton(right, controlTop, glow, isCurrentPage);
				if (isCurrentPage) dropdownOption.row.set(rowLeft, top, rowRight, bottom);
			}
		}
		draw.setFade(before);
	}

	boolean click(List<OptionGroup> groups) {
		for (OptionGroup group : groups) {
			for (Option option : group.options()) {
				if (option.usable() && click(option)) return true;
			}
		}
		return false;
	}

	private boolean click(Option option) {
		return switch (option) {
			case SwitchOption switchOption -> {
				boolean hit = pointer.in(switchOption.row);
				if (hit) switchOption.flip();
				yield hit;
			}
			case ButtonOption buttonOption -> {
				boolean hit = pointer.in(buttonOption.row);
				if (hit) buttonOption.press.run();
				yield hit;
			}
			case DropdownOption dropdownOption -> {
				boolean hit = pointer.in(dropdownOption.row);
				if (hit) dropdownOption.dropdown.open();
				yield hit;
			}
		};
	}
}
