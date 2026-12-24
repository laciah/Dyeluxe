package com.dyeluxe.aura.layered;

import com.dyeluxe.aura.engine.Range;

import java.util.OptionalDouble;

public final class TrailLayer {
	private static final double USUAL_SPEED_KEPT = 0.93;

	final ParticleLook look;
	int[] colours;
	double amount;
	double speedKept;
	double slowdown = USUAL_SPEED_KEPT;
	double gravity;
	OptionalDouble rise = OptionalDouble.empty();
	double opacity;
	Range size;
	Range life;

	private TrailLayer(ParticleLook look) {
		this.look = look;
	}

	public static TrailLayer trail(ParticleLook look) {
		return new TrailLayer(look);
	}

	public TrailLayer colours(int... anyOfThese) {
		colours = anyOfThese;
		return this;
	}

	public TrailLayer amount(double perTick) {
		amount = perTick;
		return this;
	}

	public TrailLayer speedKept(double share) {
		speedKept = share;
		return this;
	}

	public TrailLayer slowdown(double speedKeptPerTick) {
		slowdown = speedKeptPerTick;
		return this;
	}

	public TrailLayer size(double smallest, double biggest) {
		size = new Range(smallest, biggest);
		return this;
	}

	public TrailLayer life(double shortest, double longest) {
		life = new Range(shortest, longest);
		return this;
	}

	public TrailLayer gravity(double perTick) {
		gravity = perTick;
		return this;
	}

	public TrailLayer rise(double perTick) {
		rise = OptionalDouble.of(perTick);
		return this;
	}

	public TrailLayer opacity(double amount) {
		opacity = amount;
		return this;
	}
}
