package com.dyeluxe.aura.dye;

import com.dyeluxe.aura.engine.AuraRandom;
import com.dyeluxe.aura.engine.RingParticle;
import com.dyeluxe.aura.engine.RingSpot;
import com.dyeluxe.aura.layered.LayeredAura;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static com.dyeluxe.aura.engine.Fling.outward;
import static com.dyeluxe.aura.layered.AuraLayer.ring;
import static com.dyeluxe.aura.layered.GameLook.DUST;
import static com.dyeluxe.aura.layered.GameLook.FIREWORK;
import static com.dyeluxe.aura.layered.GameLook.NOTE;
import static com.dyeluxe.aura.layered.GameLook.STILL_GLOW;
import static com.dyeluxe.aura.layered.SpriteLook.BINGO_NUMBER;
import static com.dyeluxe.aura.layered.TrailLayer.trail;

public final class BingoBlueAura extends LayeredAura {
	private static final int BLUE = 0x283CC8;
	private static final int DEEP_BLUE = 0x141E8C;
	private static final int LIGHT_BLUE = 0x7896FF;
	private static final int WHITE = 0xFFFFFF;
	private static final int GOLD = 0xFFC83C;
	private static final int[] NOTE_COLOURS = {LIGHT_BLUE, WHITE};

	private static final double FULL_TURN = Math.PI * 2;
	private static final int BALLS = 5;
	private static final int BALLS_TICK = 3;
	private static final double BALL_RADIUS = 2.1;
	private static final double BALL_SIZE = 0.14;
	private static final double BALL_SPIN = 0.05;
	private static final double BALL_BURST_SPIN = 1.6;
	private static final int BALL_LIFE_AFTER_BURST = 12;
	private static final double LOWEST_BOUNCE = 1.0;
	private static final double BOUNCE_HEIGHT = 0.9;
	private static final double BOUNCE_SPEED = 0.22;
	private static final double BOUNCE_DELAY_PER_BALL = 1.9;

	private static final int TICKS_BETWEEN_NOTES = 4;
	private static final double NOTE_ABOVE_BALL = 0.2;
	private static final double NOTE_SIZE = 0.09;
	private static final int NOTE_LIFE = 14;
	private static final Vec3 NOTE_SPEED = new Vec3(0, 0.035, 0);
	private static final double NOTE_SLOWDOWN = 0.95;

	private final List<RingParticle> balls = new ArrayList<>();

	public BingoBlueAura() {
		super(outward(0.04, 0.07).spinning(1.8).upward(0.01, 0.04).slowdown(0.93).lasting(8, 12).gravity(0.005));
		around(
				ring(DUST)
						.colours(BLUE, DEEP_BLUE, LIGHT_BLUE)
						.amount(7).spin(0.09).climb(0.05)
						.radius(1.25, 1.6).height(0.5, 0.9)
						.life(20, 26).size(0.07, 0.11),
				ring(BINGO_NUMBER)
						.colours(GOLD)
						.amount(0.3).spin(0.09).climb(0.05)
						.radius(1.3, 1.6).height(0.5, 0.9)
						.life(18, 24).size(0.2, 0.2));
		leaving(
				trail(FIREWORK)
						.colours(LIGHT_BLUE, WHITE, BLUE)
						.amount(6).speedKept(1.6)
						.life(6, 11).size(0.07, 0.07),
				trail(NOTE)
						.colours(NOTE_COLOURS)
						.amount(0.8).speedKept(0.8).rise(0.05)
						.life(12, 12).size(0.09, 0.09),
				trail(BINGO_NUMBER)
						.colours(GOLD)
						.amount(0.3).speedKept(1.2)
						.life(8, 12).size(0.2, 0.2));
	}

	@Override
	protected void reset() {
		balls.clear();
	}

	@Override
	protected void animate() {
		super.animate();
		if (tick == BALLS_TICK) spawnBalls();
		for (int index = 0; index < balls.size(); index++) {
			double bounce = Math.abs(Math.sin((tick + 1) * BOUNCE_SPEED + index * BOUNCE_DELAY_PER_BALL));
			balls.get(index).hoverAt(LOWEST_BOUNCE + BOUNCE_HEIGHT * bounce);
		}
	}

	private void spawnBalls() {
		int life = BURST_TICK - tick + BALL_LIFE_AFTER_BURST;
		for (int index = 0; index < BALLS; index++) {
			RingSpot spot = new RingSpot(index * FULL_TURN / BALLS, BALL_RADIUS, LOWEST_BOUNCE);
			Particle particle = STILL_GLOW.make(particles, ring.point(spot), BALL_SIZE, life, WHITE);
			RingParticle ball = ring.swirl(particle, life, spot, BALL_SPIN, 0).burstSpin(BALL_BURST_SPIN);
			if (ball.exists()) balls.add(ball);
		}
	}

	@Override
	protected void prepare(Vec3 position) {
		super.prepare(position);
		STILL_GLOW.load(particles, position);
	}

	@Override
	protected void spawn() {
		super.spawn();
		if (tick % TICKS_BETWEEN_NOTES == 0) spawnNote();
	}

	private void spawnNote() {
		List<RingParticle> circling = balls.stream().filter(RingParticle::isCircling).toList();
		if (circling.isEmpty()) return;
		RingParticle ball = circling.get(AuraRandom.below(circling.size()));
		Vec3 position = ring.point(ball.above(NOTE_ABOVE_BALL));
		Particle note = NOTE.make(particles, position, NOTE_SIZE, NOTE_LIFE, AuraRandom.pick(NOTE_COLOURS));
		ring.drift(note, NOTE_LIFE, position, NOTE_SPEED, NOTE_SLOWDOWN);
	}
}
