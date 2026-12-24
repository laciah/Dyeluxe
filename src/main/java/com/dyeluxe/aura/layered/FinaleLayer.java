package com.dyeluxe.aura.layered;

import com.dyeluxe.aura.engine.Range;

public final class FinaleLayer {
	final ParticleLook look;
	int[] colours;
	int count;
	Range size;
	Range radius;
	Range height;
	double opacity;
	int life;

	private FinaleLayer(ParticleLook look) {
		this.look = look;
	}

	public static FinaleLayer finale(ParticleLook look) {
		return new FinaleLayer(look);
	}

	public FinaleLayer colours(int... anyOfThese) {
		colours = anyOfThese;
		return this;
	}

	public FinaleLayer count(int howMany) {
		count = howMany;
		return this;
	}

	public FinaleLayer size(double smallest, double biggest) {
		size = new Range(smallest, biggest);
		return this;
	}

	public FinaleLayer radius(double from, double to) {
		radius = new Range(from, to);
		return this;
	}

	public FinaleLayer height(double from, double to) {
		height = new Range(from, to);
		return this;
	}

	public FinaleLayer life(int ticks) {
		life = ticks;
		return this;
	}

	public FinaleLayer opacity(double amount) {
		opacity = amount;
		return this;
	}
}
