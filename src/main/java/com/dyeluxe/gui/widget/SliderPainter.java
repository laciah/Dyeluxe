package com.dyeluxe.gui.widget;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.render.Easing;

public final class SliderPainter {
	private static final int FULL = 100;
	private static final int LINE_HEIGHT = 4;
	private static final int KNOB = 10;

	private final Painter draw;
	private final Accent accent;

	public SliderPainter(Painter draw, Accent accent) {
		this.draw = draw;
		this.accent = accent;
	}

	public void draw(HitBox slider, int percent) {
		int knob = draw.pixels(KNOB);
		int knobLeft = slider.left() + (int) Math.round((slider.right() - slider.left() - knob) * percent / (double) FULL);
		int knobRight = knobLeft + knob;
		int middle = (slider.top() + slider.bottom()) / 2;
		int lineHeight = draw.pixels(LINE_HEIGHT);
		int lineTop = middle - lineHeight / 2;
		int lineBottom = lineTop + lineHeight;
		draw.round(slider.left(), lineTop, slider.right(), lineBottom, lineHeight / 2.0, Palette.SWITCH_OFF);
		draw.round(slider.left(), lineTop, knobRight, lineBottom, lineHeight / 2.0, accent.switchOn());

		int knobTop = middle - knob / 2;
		draw.round(knobLeft, knobTop, knobRight, knobTop + knob, knob / 2.0, Palette.KNOB_ON);
	}

	public int percentAt(double pointerX, HitBox slider) {
		double halfKnob = draw.pixels(KNOB) / 2.0;
		return percentBetween(pointerX, slider.left() + halfKnob, slider.right() - halfKnob);
	}

	static int percentBetween(double position, double start, double end) {
		return (int) Math.round(Easing.progress(position, start, end) * FULL);
	}
}
