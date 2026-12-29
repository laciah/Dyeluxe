package com.dyeluxe.gui.widget;

import com.dyeluxe.gui.draw.Label;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public final class SliderValue {
	private static final int NOT_HELD = -1;

	private final IntSupplier saved;
	private final IntConsumer save;
	private int held = NOT_HELD;
	private Label number;
	private int numberFor = NOT_HELD;

	public SliderValue(IntSupplier saved, IntConsumer save) {
		this.saved = saved;
		this.save = save;
	}

	public boolean isHeld() {
		return held != NOT_HELD;
	}

	public int percent() {
		return isHeld() ? held : saved.getAsInt();
	}

	public Label number() {
		int percent = percent();
		if (numberFor != percent) {
			numberFor = percent;
			number = new Label(percent + "%");
		}
		return number;
	}

	public void move(int percent) {
		held = percent;
	}

	public void letGo() {
		if (!isHeld()) return;
		if (held != saved.getAsInt()) save.accept(held);
		held = NOT_HELD;
	}
}
