package com.dyeluxe.aura.engine;

import com.dyeluxe.totem.TotemCurve;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public abstract class DyeAura {
	protected static final int BURST_TICK = 33;
	private static final int IDLE = -1;
	private static final int TRAIL_TICKS = 5;
	private static final int LAST_SPAWN_ENDS = 44;
	private static final int LAST_TICK = 50;
	private static final int TOTEM_TICKS = 40;
	private static final double INTENSITY = 1.4;
	private static final int SHORTEST_LIFE = 4;
	private static final double TOO_WEAK = 0.02;

	protected final Ring ring = new Ring();
	protected ParticleMaker particles;
	protected int tick = IDLE;

	private final Fling fling;
	private AuraStage stage;
	private double strength;

	protected DyeAura(Fling fling) {
		this.fling = fling;
	}

	public final void start(AuraStage newStage) {
		stop();
		stage = newStage;
		particles = new ParticleMaker(newStage);
		tick = 0;
		Entity wearer = stage.wearer();
		if (wearer != null) prepare(wearer.position());
		step();
	}

	public final void tick() {
		if (tick < 0) return;
		tick++;
		if (tick > LAST_TICK) stop();
		else step();
	}

	public final void stop() {
		ring.clear();
		tick = IDLE;
		reset();
	}

	protected void prepare(Vec3 at) {}

	protected void reset() {}

	protected void animate() {}

	protected abstract void spawn();

	protected abstract void leaveTrails();

	protected final int spawnCount(double perTick) {
		return AuraRandom.count(perTick * strength * INTENSITY);
	}

	protected final int trailCount(double perTick) {
		return AuraRandom.count(perTick * INTENSITY);
	}

	protected final int spawnLife(Range life) {
		return Math.max(SHORTEST_LIFE, Math.min((int) life.random(), LAST_SPAWN_ENDS - tick));
	}

	protected final double lookAngle() {
		Vec3 look = stage.wearer().getLookAngle();
		return Math.atan2(look.z, look.x);
	}

	private void step() {
		Entity wearer = stage.wearer();
		if (wearer == null || Minecraft.getInstance().level == null) {
			stop();
			return;
		}
		ring.moveTo(stage.centre(wearer));
		strength = totemCurve(tick);
		animate();
		if (tick < BURST_TICK && strength > TOO_WEAK) spawn();
		ring.windUp(tick);
		if (tick == BURST_TICK) ring.fling(fling);
		if (tick >= BURST_TICK && tick < BURST_TICK + TRAIL_TICKS) leaveTrails();
		ring.advance();
	}

	private static double totemCurve(int tick) {
		if (tick < 0 || tick >= TOTEM_TICKS) return 0;
		double swing = TotemCurve.swing(tick / (double) TOTEM_TICKS);
		return Math.max(0, Math.sin(swing * Math.PI));
	}
}
