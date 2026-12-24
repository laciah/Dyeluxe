package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.TextWrap;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.gui.widget.WarningBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.BooleanSupplier;

final class OtherModsWarning {
	private static final String ADVICE = "Turn them off in those mods, or both will play at once.";
	private static final int BUTTON_HEIGHT = 16;
	private static final int BUTTON_PADDING = 8;
	private static final int BUTTON_CORNER = 3;
	private static final int BUTTON_RIGHT = 9;
	private static final int GAP_BESIDE_BUTTON = 8;
	private static final int GAP_ABOVE_BUTTON = 6;
	private static final int PADDING = 7;
	private static final int MOST_LINES_BESIDE_BUTTON = 3;
	private static final int NARROWEST_TEXT = 40;

	private final String problem;
	private final BooleanSupplier understood;
	private final Runnable understand;
	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final WarningBox box;
	private final Label understandText = new Label("I understand");
	private final SwitchMotion motion = new SwitchMotion();
	private final HitBox button = new HitBox();

	private int room = -1;
	private int version;
	private boolean buttonBelow;
	private List<FormattedCharSequence> lines = List.of();
	private int height;

	OtherModsWarning(String mods, BooleanSupplier understood, Runnable understand,
			Painter draw, Pointer pointer, FrameClock clock) {
		problem = "Other mods (" + mods + ") have animations too.";
		this.understood = understood;
		this.understand = understand;
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		box = new WarningBox(draw);
	}

	boolean pending() {
		return !understood.getAsBoolean();
	}

	double follow(boolean isCurrentPage) {
		return motion.follow(pending(), isCurrentPage, clock.seconds());
	}

	int height(int left, int right) {
		int newRoom = box.textRoom(left, right);
		int newVersion = draw.window().version();
		if (newRoom != room || newVersion != version) {
			room = newRoom;
			version = newVersion;
			layOut();
		}
		return height;
	}

	private void layOut() {
		lines = wrapped(room - buttonWidth() - draw.pixels(GAP_BESIDE_BUTTON));
		buttonBelow = lines.size() > MOST_LINES_BESIDE_BUTTON;
		if (buttonBelow) lines = wrapped(room);

		int textHeight = WarningBox.textHeight(lines.size());
		int insideHeight = buttonBelow
				? textHeight + GAP_ABOVE_BUTTON + BUTTON_HEIGHT
				: Math.max(textHeight, BUTTON_HEIGHT);
		height = draw.pixels(PADDING + insideHeight + PADDING);
	}

	private List<FormattedCharSequence> wrapped(int pixels) {
		int width = Math.max(NARROWEST_TEXT, pixels / draw.onePixel());
		boolean oneLineEach = draw.font().width(problem) <= width && draw.font().width(ADVICE) <= width;
		String between = oneLineEach ? "\n" : " ";
		return TextWrap.wrap(draw.font(), Component.literal(problem + between + ADVICE), width);
	}

	private int buttonWidth() {
		int textWidth = draw.width(understandText) - draw.onePixel();
		return textWidth + 2 * draw.pixels(BUTTON_PADDING);
	}

	void draw(int left, int right, int top, boolean canHover, boolean isCurrentPage) {
		box.draw(left, top, right, height, lines);
		int buttonHeight = draw.pixels(BUTTON_HEIGHT);
		if (buttonBelow) {
			int buttonTop = top + height - draw.pixels(PADDING) - buttonHeight;
			drawButton(left + box.textLeft(), buttonTop, canHover, isCurrentPage);
		} else {
			int buttonLeft = right - draw.pixels(BUTTON_RIGHT) - buttonWidth();
			drawButton(buttonLeft, top + (height - buttonHeight) / 2, canHover, isCurrentPage);
		}
	}

	private void drawButton(int left, int top, boolean canHover, boolean isCurrentPage) {
		int right = left + buttonWidth();
		int bottom = top + draw.pixels(BUTTON_HEIGHT);
		boolean hovered = canHover && pending() && pointer.in(left, top, right, bottom);
		int background = hovered ? Palette.WARNING_BUTTON_HOVER : Palette.WARNING_BUTTON;
		draw.round(left, top, right, bottom, draw.pixels(BUTTON_CORNER), background);
		int textTop = top + draw.pixels((BUTTON_HEIGHT - Painter.TEXT_HEIGHT) / 2);
		draw.text(understandText, left + draw.pixels(BUTTON_PADDING), textTop, Palette.WARNING_BAR, true);
		if (isCurrentPage) button.set(left, top, right, bottom);
	}

	boolean click() {
		if (!pending() || !pointer.in(button)) return false;
		understand.run();
		return true;
	}
}
