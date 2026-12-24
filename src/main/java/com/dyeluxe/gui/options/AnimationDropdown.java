package com.dyeluxe.gui.options;

import com.dyeluxe.config.Settings;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.popup.OpenPopup;
import com.dyeluxe.pirate.PiratePopup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class AnimationDropdown extends Dropdown {
	private static final int SMALLEST_WIDTH = 96;
	private static final List<Settings.Animation> ALL = List.of(Settings.Animation.values());
	private static final Map<Settings.Animation, Component> HINTS = Map.of(
			Settings.Animation.TOTEM, Component.literal("Pops the totem of undying animation for the dye on screen."),
			Settings.Animation.PIRATE, Component.literal("Yes, the pirate token animation plays for the dye."),
			Settings.Animation.NONE, Component.literal("No animation gets played on dye drop."));

	private final Map<Settings.Animation, Label> labels = new EnumMap<>(Settings.Animation.class);

	AnimationDropdown(Painter draw, Pointer pointer, Accent accent, OpenPopup openPopup) {
		super(draw, pointer, accent, openPopup);
		for (Settings.Animation animation : ALL) labels.put(animation, new Label(animation.label));
	}

	Component hint() {
		return HINTS.get(Settings.animation());
	}

	private Label chosen() {
		return labels.get(Settings.animation());
	}

	@Override
	int width() {
		int aroundText = draw.pixels(TEXT_LEFT) + draw.width(chosen()) + draw.pixels(TEXT_RIGHT);
		return Math.max(draw.pixels(SMALLEST_WIDTH), aroundText) + 2 * BORDER;
	}

	@Override
	void drawChosen(int left, int top, int right) {
		draw.text(chosen(), left, top, Palette.NAME, true);
	}

	@Override
	public void draw() {
		int padding = draw.pixels(PANEL_PADDING);
		int top = button.bottom() + draw.pixels(GAP_ABOVE_PANEL);
		rowsTop = top + BORDER + padding;
		panel.set(button.left(), top, button.right(), rowsTop + ALL.size() * rowHeight() + padding + BORDER);
		drawPanelBackground();
		int hovered = hoveredRow(rowsLeft(), rowsRight(), ALL.size());
		for (int row = 0; row < ALL.size(); row++) drawRow(ALL.get(row), rowsTop + row * rowHeight(), row == hovered);
	}

	private void drawRow(Settings.Animation animation, int top, boolean hovered) {
		int left = rowsLeft();
		if (hovered) draw.round(left, top, rowsRight(), top + rowHeight(), draw.pixels(ROW_CORNER), Palette.ROW_HOVER);
		int colour = hovered ? Palette.WHITE : Palette.ROW_TEXT;
		if (animation == Settings.animation()) colour = accent.bright();
		draw.text(labels.get(animation), left + draw.pixels(ROW_TEXT_LEFT), top + draw.pixels(ROW_TEXT_TOP), colour, false);
	}

	@Override
	public void click(boolean select) {
		int row = rowUnderPointer(ALL.size());
		if (row >= 0) pick(ALL.get(row));
	}

	private void pick(Settings.Animation animation) {
		Settings.setAnimation(animation);
		openPopup.close();
		if (animation == Settings.Animation.PIRATE) PiratePopup.preload();
	}

	@Override
	public boolean scroll(double amount) {
		return true;
	}

	@Override
	public void keyPressed(KeyEvent event) {
		if (event.isEscape()) openPopup.close();
	}
}
