package com.dyeluxe.pirate.art;

import java.awt.Color;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RadialGradientPaint;
import java.util.ArrayList;
import java.util.List;

final class Fade {
	static final double HALFWAY = 0.5;

	private final List<Float> places = new ArrayList<>();
	private final List<Color> colours = new ArrayList<>();

	private Fade() {}

	static Fade from(Color first) {
		return new Fade().then(0, first);
	}

	Fade then(double place, Color colour) {
		places.add((float) place);
		colours.add(colour);
		return this;
	}

	Fade to(Color last) {
		return then(1, last);
	}

	Paint sideways(double left, double right) {
		return line(left, 0, right, 0);
	}

	Paint down(double top, double bottom) {
		return line(0, top, 0, bottom);
	}

	Paint line(double fromX, double fromY, double toX, double toY) {
		return new LinearGradientPaint((float) fromX, (float) fromY, (float) toX, (float) toY, placeArray(), colourArray());
	}

	Paint outward(double middleX, double middleY, double radius) {
		return new RadialGradientPaint((float) middleX, (float) middleY, (float) radius, placeArray(), colourArray());
	}

	private float[] placeArray() {
		float[] array = new float[places.size()];
		for (int index = 0; index < array.length; index++) array[index] = places.get(index);
		return array;
	}

	private Color[] colourArray() {
		return colours.toArray(Color[]::new);
	}
}
