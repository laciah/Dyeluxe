package com.dyeluxe.gui.draw;

public final class Accent {
	private int line;
	private int bright;
	private int switchOn;
	private int title;

	public void use(int rgb) {
		int[] tones = Colours.tones(rgb);
		line = tones[0];
		bright = tones[1];
		switchOn = Colours.deeper(bright);
		title = Colours.titleShade(line);
	}

	public int line() {
		return line;
	}

	public int bright() {
		return bright;
	}

	public int switchOn() {
		return switchOn;
	}

	public int title() {
		return title;
	}
}
