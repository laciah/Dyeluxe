package com.dyeluxe.gui.widget;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.render.ColourMix;
import com.dyeluxe.render.Easing;

public final class SwitchPainter {
	private final Painter draw;
	private final Accent accent;
	private final SwitchSize size;

	public SwitchPainter(Painter draw, Accent accent, SwitchSize size) {
		this.draw = draw;
		this.accent = accent;
		this.size = size;
	}

	public int width() {
		return draw.pixels(size.width());
	}

	public void draw(int left, int top, double shown, double awake) {
		double on = Easing.smoothStep(shown);
		int width = width();
		int height = draw.pixels(size.height());
		int padding = draw.pixels(size.padding());
		int knob = draw.pixels(size.knob());
		int colour = ColourMix.mix(Palette.SWITCH_OFF, accent.switchOn(), on * awake);
		draw.round(left, top, left + width, top + height, height / 2.0, colour);
		int knobX = (int) Math.round(left + padding + draw.pixels(size.travel()) * on);
		int knobColour = ColourMix.mix(Palette.KNOB_OFF, Palette.KNOB_ON, on);
		draw.round(knobX, top + padding, knobX + knob, top + padding + knob, knob / 2.0, knobColour);
	}
}
