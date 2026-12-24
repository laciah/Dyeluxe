package com.dyeluxe.aura.layered;

import com.dyeluxe.aura.engine.Range;

public final class AuraLayer {
	private static final double USUAL_SPEED_KEPT = 0.98;

	enum Shape { RING, ARMS, HALO, RISE, RAIN }

	final Shape shape;
	final ParticleLook look;
	int[] colours;
	boolean coloursFromInside;
	Range radius;
	Range height;
	Range life;
	Range size;

	double amount;
	int arms;
	int dots;
	int everyTicks;
	double startAngle;
	double wobble;

	double spin;
	double spinAfterwards;
	double burstSpin;
	double climb;
	double shrink = 1;

	Range speed;
	double outward;
	double slowdown = USUAL_SPEED_KEPT;
	double gravity;
	double opacity;

	private AuraLayer(Shape shape, ParticleLook look) {
		this.shape = shape;
		this.look = look;
	}

	public static AuraLayer ring(ParticleLook look) {
		return new AuraLayer(Shape.RING, look);
	}

	public static AuraLayer arms(ParticleLook look) {
		return new AuraLayer(Shape.ARMS, look);
	}

	public static AuraLayer halo(ParticleLook look) {
		return new AuraLayer(Shape.HALO, look);
	}

	public static AuraLayer rise(ParticleLook look) {
		return new AuraLayer(Shape.RISE, look);
	}

	public static AuraLayer rain(ParticleLook look) {
		return new AuraLayer(Shape.RAIN, look);
	}

	public AuraLayer colours(int... anyOfThese) {
		colours = anyOfThese;
		return this;
	}

	public AuraLayer coloursFromInside(int... insideToOutside) {
		colours = insideToOutside;
		coloursFromInside = true;
		return this;
	}

	public AuraLayer amount(double perTick) {
		amount = perTick;
		return this;
	}

	public AuraLayer arms(int count) {
		arms = count;
		return this;
	}

	public AuraLayer dots(int count) {
		dots = count;
		return this;
	}

	public AuraLayer everyTicks(int ticks) {
		everyTicks = ticks;
		return this;
	}

	public AuraLayer startAngle(double angle) {
		startAngle = angle;
		return this;
	}

	public AuraLayer wobble(double angle) {
		wobble = angle;
		return this;
	}

	public AuraLayer radius(double from, double to) {
		radius = new Range(from, to);
		return this;
	}

	public AuraLayer height(double from, double to) {
		height = new Range(from, to);
		return this;
	}

	public AuraLayer life(double shortest, double longest) {
		life = new Range(shortest, longest);
		return this;
	}

	public AuraLayer size(double smallest, double biggest) {
		size = new Range(smallest, biggest);
		return this;
	}

	public AuraLayer spin(double perTick) {
		spin = perTick;
		return this;
	}

	public AuraLayer spinAfterwards(double perTick) {
		spinAfterwards = perTick;
		return this;
	}

	public AuraLayer burstSpin(double timesFaster) {
		burstSpin = timesFaster;
		return this;
	}

	public AuraLayer climb(double perTick) {
		climb = perTick;
		return this;
	}

	public AuraLayer shrink(double sizeKeptPerTick) {
		shrink = sizeKeptPerTick;
		return this;
	}

	public AuraLayer speed(double perTick) {
		return speed(perTick, perTick);
	}

	public AuraLayer speed(double slowest, double fastest) {
		speed = new Range(slowest, fastest);
		return this;
	}

	public AuraLayer outward(double perTick) {
		outward = perTick;
		return this;
	}

	public AuraLayer slowdown(double speedKeptPerTick) {
		slowdown = speedKeptPerTick;
		return this;
	}

	public AuraLayer gravity(double perTick) {
		gravity = perTick;
		return this;
	}

	public AuraLayer opacity(double amount) {
		opacity = amount;
		return this;
	}
}
