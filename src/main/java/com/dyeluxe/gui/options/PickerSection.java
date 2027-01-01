package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.gui.page.InWorld;
import com.dyeluxe.gui.picker.DropPicker;
import com.dyeluxe.gui.popup.OpenPopup;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

final class PickerSection {
	private static final int SMALLEST_HEIGHT = 150;
	private static final int NARROWEST_BESIDE = 200;
	private static final Label TITLE = new Label("Choose Your Drop Animations");
	private static final Component NEEDS_ANIMATION = Component.literal("Choose a drop animation first.");
	private static final Component NEEDS_WORLD = Component.literal("Join a world to choose drops.");

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final Accent accent;
	private final OpenPopup popup;
	private final DropPicker picker;
	private final boolean besideOptions;
	private final BooleanSupplier animated;
	private final Component description;
	private final SwitchMotion wakingUp = new SwitchMotion();
	private final HitBox whole = new HitBox();
	private final HitBox inside = new HitBox();
	private boolean shown;

	PickerSection(Painter draw, Pointer pointer, FrameClock clock, Accent accent, OpenPopup popup,
			DropPicker picker, boolean besideOptions, BooleanSupplier animated, String description) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.accent = accent;
		this.popup = popup;
		this.picker = picker;
		this.besideOptions = besideOptions;
		this.animated = animated;
		this.description = Component.literal(description);
	}

	private boolean usable() {
		return animated.getAsBoolean() && InWorld.now();
	}

	boolean matches(String typed) {
		String search = OptionSearch.cleaned(typed);
		return Option.has(TITLE.text(), search) || Option.has(description, search);
	}

	void hide() {
		shown = false;
	}

	boolean fitsBeside(int room) {
		return besideOptions && room >= draw.pixels(NARROWEST_BESIDE);
	}

	int height(int room) {
		return Math.max(room, draw.pixels(SMALLEST_HEIGHT));
	}

	void draw(int left, int right, int top, int height, boolean isCurrentPage) {
		shown = true;
		int insideTop = top + draw.pixels(picker.titleHeight());
		whole.set(left, top, right, top + height);
		inside.set(left, insideTop, right, top + height);
		double awake = wakingUp.follow(usable(), isCurrentPage, clock.seconds());
		double before = draw.fade();
		double brightness = OptionRows.GREYED_OUT + (1 - OptionRows.GREYED_OUT) * awake;
		draw.setFade(before * brightness);
		draw.text(TITLE.fitted(draw, picker.titleRoom(right - left)), left, top, accent.title(), true);
		boolean inView = pointer.between(draw.window().pageTop(), draw.window().pageBottom());
		boolean canHover = isCurrentPage && inView && usable() && !popup.any();
		if (InWorld.now()) picker.draw(inside, brightness, canHover, isCurrentPage);
		else draw.text(NEEDS_WORLD, left, insideTop, Palette.NAME, true);
		draw.setFade(before);
	}

	private boolean onPicker() {
		return pointer.in(inside) || picker.hasButtonAt(pointer);
	}

	Component hint() {
		if (!shown || !pointer.in(whole)) return null;
		if (!animated.getAsBoolean()) return NEEDS_ANIMATION;
		if (!InWorld.now()) return NEEDS_WORLD;
		return onPicker() ? null : description;
	}

	boolean click() {
		if (!shown || !usable() || !onPicker()) return false;
		picker.click();
		return true;
	}

	boolean scroll(double amount) {
		return shown && usable() && picker.scroll(amount);
	}
}
