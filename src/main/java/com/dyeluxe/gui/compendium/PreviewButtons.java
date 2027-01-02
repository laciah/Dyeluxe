package com.dyeluxe.gui.compendium;

import com.dyeluxe.config.Settings;
import com.dyeluxe.drop.DropPreview;
import com.dyeluxe.dye.Dyes;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.totem.PopMode;
import net.minecraft.network.chat.Component;

import java.util.List;

final class PreviewButtons {
	static final int HEIGHT = 32;

	private static final int BUTTON_HEIGHT = 18;
	private static final int TEXT_TOP = 5;
	private static final int GAP = 4;
	private static final int CORNER_RADIUS = 4;
	private static final double GREYED_OUT = 0.32;
	private static final Component BOUGHT = Component.literal("Bought dyes can't be doubled or deleted.");
	private static final Component NEEDS_ANIMATION = Component.literal("Choose a drop animation in Effects first.");
	private static final Component NEEDS_HELMET = Component.literal("Turn on High Class Archfiend Helmet in Effects first.");

	private record Button(Label text, int colour, PopMode result, HitBox area) {
		Button(String text, int colour, PopMode result) {
			this(new Label(text), colour, result, new HitBox());
		}
	}

	private final Painter draw;
	private final Pointer pointer;
	private final Label title = new Label("Preview Drop");
	private final List<Button> buttons = List.of(
			new Button("Drop", Palette.NAME, PopMode.NONE),
			new Button("Double", Palette.DOUBLED, PopMode.DOUBLED),
			new Button("Delete", Palette.DELETED, PopMode.DELETED));

	PreviewButtons(Painter draw, Pointer pointer) {
		this.draw = draw;
		this.pointer = pointer;
	}

	void hide() {
		for (Button button : buttons) button.area().clear();
	}

	void draw(String dye, int left, int right, int bottom, boolean canHover) {
		int titleTop = bottom - draw.pixels(HEIGHT);
		draw.text(title, middle(left, right, title), titleTop, Palette.TAB_TEXT, true);

		int top = bottom - draw.pixels(BUTTON_HEIGHT);
		int gap = draw.pixels(GAP);
		int width = (right - left - gap * (buttons.size() - 1)) / buttons.size();
		int buttonLeft = left;
		for (Button button : buttons) {
			button.area().set(buttonLeft, top, buttonLeft + width, bottom);
			draw(button, whyGrey(dye, button.result()) == null, canHover);
			buttonLeft += width + gap;
		}
	}

	private void draw(Button button, boolean usable, boolean canHover) {
		HitBox area = button.area();
		boolean hovered = usable && canHover && pointer.in(area);
		double before = draw.fade();
		if (!usable) draw.setFade(before * GREYED_OUT);
		draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER_RADIUS),
				hovered ? Palette.PREVIEW_BUTTON_HOVER : Palette.PREVIEW_BUTTON);
		Label text = button.text().fitted(draw, area.right() - area.left());
		draw.text(text, middle(area.left(), area.right(), text), area.top() + draw.pixels(TEXT_TOP), button.colour(), true);
		draw.setFade(before);
	}

	private int middle(int left, int right, Label text) {
		return left + (right - left - draw.width(text)) / 2;
	}

	static Component whyGrey(String dye, PopMode result) {
		boolean needsHelmet = result != PopMode.NONE;
		if (needsHelmet && Dyes.bought(dye)) return BOUGHT;
		if (Settings.animation() == Settings.Animation.NONE) return NEEDS_ANIMATION;
		return needsHelmet && !Settings.archfiendHelmet() ? NEEDS_HELMET : null;
	}

	Component hint(String dye) {
		Button button = underPointer();
		return button == null ? null : whyGrey(dye, button.result());
	}

	void click(String dye) {
		Button button = underPointer();
		if (button != null && whyGrey(dye, button.result()) == null) DropPreview.play(dye, button.result());
	}

	private Button underPointer() {
		for (Button button : buttons) {
			if (pointer.in(button.area())) return button;
		}
		return null;
	}
}
