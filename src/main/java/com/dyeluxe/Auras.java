package com.dyeluxe;

import static com.dyeluxe.Auras.ParticleFx.*;
import static com.dyeluxe.Auras.RingFx.*;
import static com.dyeluxe.Auras.SketchAura.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

final class Auras {
	private static final DyeFx[] VEILS = {PureBlackAura.FX, PureWhiteAura.FX, ChocolateAura.FX, BingoBlueAura.FX, ArchfiendAura.FX, SangriaAura.FX, CeladonAura.FX};

	private static net.minecraft.world.entity.Entity other;
	private static long ownUntil;
	private static final long AURA_NANOS = 8_000_000_000L;

	private Auras() {}

	static net.minecraft.world.entity.Entity target() {
		var o = other;
		if (o == null) return net.minecraft.client.Minecraft.getInstance().player;
		return o.isRemoved() ? null : o;
	}

	static void start(String dye) {
		other = null;
		if (run(dye)) ownUntil = System.nanoTime() + AURA_NANOS;
	}

	static void startOn(String dye, net.minecraft.world.entity.Entity player) {
		if (player == null || System.nanoTime() < ownUntil || aura(dye) == null) return;
		other = player;
		run(dye);
	}

	private static long runningUntil;

	private static boolean run(String dye) {
		Runnable go = aura(dye);
		if (go == null) return false;
		stop();
		go.run();
		runningUntil = System.nanoTime() + AURA_NANOS;
		return true;
	}

	private static Runnable aura(String dye) {
		return switch (dye) {
			case "Pure Black Dye" -> PureBlackAura.FX::start;
			case "Pure White Dye" -> PureWhiteAura.FX::start;
			case "Chocolate Dye" -> ChocolateAura.FX::start;
			case "Bingo Blue Dye" -> BingoBlueAura.FX::start;
			case "Archfiend Dye" -> ArchfiendAura.FX::start;
			case "Sangria Dye" -> SangriaAura.FX::start;
			case "Celadon Dye" -> CeladonAura.FX::start;
			case "Iceberg Dye" -> IcebergAura::start;
			case "Aquamarine Dye" -> AquamarineAura::start;
			case "Periwinkle Dye" -> PeriwinkleAura::start;
			default -> {
				SketchAura s = Sketches.BY_DYE.get(dye);
				yield s == null ? null : s::start;
			}
		};
	}

	record Dot(double x, double y, double z, double size, TextureAtlasSprite sprite, int argb) {}

	private static final List<Particle> PREVIEW = new ArrayList<>();
	private static boolean previewing;
	private static Vec3 origin = Vec3.ZERO;

	static void preview(String dye) {
		Runnable go = aura(dye);
		var player = Minecraft.getInstance().player;
		if (go == null || player == null) return;
		stop();
		other = null;
		ownUntil = 0;
		origin = player.position();
		previewing = true;
		go.run();
	}

	static void stopPreview() {
		if (previewing) stop();
	}

	static Vec3 center(net.minecraft.world.entity.Entity player) {
		return previewing ? origin : player.position();
	}

	static Particle create(Minecraft client, ParticleOptions type, double x, double y, double z, double vx, double vy, double vz) {
		if (!previewing) return client.particleEngine.createParticle(type, x, y, z, vx, vy, vz);
		Particle p = ((com.dyeluxe.mixin.ParticleEngineInvoker) client.particleEngine).dyeluxe$make(type, x, y, z, vx, vy, vz);
		if (p != null) PREVIEW.add(p);
		return p;
	}

	static void add(Minecraft client, Particle p) {
		if (previewing) PREVIEW.add(p);
		else client.particleEngine.add(p);
	}

	private static void tickPreview() {
		for (Particle p : PREVIEW) if (p.isAlive()) p.tick();
		PREVIEW.removeIf(p -> !p.isAlive());
	}

	static List<Dot> previewDots(float partial) {
		List<Dot> out = new ArrayList<>();
		if (!previewing) return out;
		for (Particle p : PREVIEW) {
			if (!p.isAlive() || !(p instanceof SingleQuadParticle quad)) continue;
			var at = (com.dyeluxe.mixin.ParticleAccessor) p;
			var look = (com.dyeluxe.mixin.SingleQuadParticleAccessor) quad;
			int a = channel(look.dyeluxe$alpha());
			if (a == 0 || look.dyeluxe$sprite() == null) continue;
			out.add(new Dot(at.dyeluxe$oldX() + (at.dyeluxe$x() - at.dyeluxe$oldX()) * partial - origin.x,
					at.dyeluxe$oldY() + (at.dyeluxe$y() - at.dyeluxe$oldY()) * partial - origin.y,
					at.dyeluxe$oldZ() + (at.dyeluxe$z() - at.dyeluxe$oldZ()) * partial - origin.z,
					quad.getQuadSize(partial), look.dyeluxe$sprite(),
					a << 24 | channel(look.dyeluxe$red()) << 16 | channel(look.dyeluxe$green()) << 8 | channel(look.dyeluxe$blue())));
		}
		return out;
	}

	private static int channel(float v) {
		return Math.round(Math.max(0, Math.min(1, v)) * 255);
	}

	static void tick() {
		if (other != null && System.nanoTime() > runningUntil) other = null;
		try {
			if (previewing) tickPreview();
			for (DyeFx fx : VEILS) fx.tick();
			IcebergAura.tick();
			AquamarineAura.tick();
			PeriwinkleAura.tick();
			for (DyeFx fx : Sketches.ALL) fx.tick();
		} catch (RuntimeException e) {
			org.slf4j.LoggerFactory.getLogger("Dyeluxe").warn("[Dyeluxe] Aura stopped after an error", e);
			stop();
		}
	}

	static void reset() {
		stop();
		other = null;
	}

	static void stop() {
		for (DyeFx fx : VEILS) fx.stop();
		IcebergAura.stop();
		AquamarineAura.stop();
		PeriwinkleAura.stop();
		for (DyeFx fx : Sketches.ALL) fx.stop();
		previewing = false;
		PREVIEW.clear();
	}

	static final class PureBlackAura extends DyeFx {
		static final PureBlackAura FX = new PureBlackAura();
		private static final int BLACK = 0x16161A, DEEP = 0x0A0A0C, GREY = 0x3E3E46, WHITE = 0xFFFFFF;
		private static final int[] DUST = {BLACK, DEEP, BLACK, GREY};

		private PureBlackAura() {
			super(1.4);
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int i = n(7 * e); i > 0; i--) {
				double a = angle(), r = between(1.25, 1.6), h = between(0.5, 0.9);
				int life = until(tick, between(20, 26)), c = pick(DUST);
				swirl(dust(client, ringPoint(center, a, r, h), between(0.08, 0.12), life, c), life, a, r, h, 0.09, 0.05);
			}
			for (int i = n(1.5 * e); i > 0; i--) {
				double a = angle(), r = between(1.3, 1.6), h = between(0.5, 0.9);
				int life = until(tick, between(12, 18));
				swirl(dust(client, ringPoint(center, a, r, h), between(0.15, 0.2), life, BLACK), life, a, r, h, 0.09, 0.05);
			}
			for (int i = n(1.5 * e); i > 0; i--) {
				double a = angle(), r = between(1.9, 2.3), h = between(2.0, 2.3);
				int life = until(tick, between(18, 24));
				Bit b = swirl(make(client, ParticleTypes.END_ROD, ringPoint(center, a, r, h), 0.06, life, WHITE), life, a, r, h, -0.06, -0.04);
				if (b != null) b.tang = 1.4;
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.04, 0.08, 1.6, 0.01, 0.04, 0.93, 8, 12, 0.01);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(7), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 12);
				Particle p = make(client, ParticleTypes.END_ROD, at, 0.06, life, WHITE);
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
			fx.shed(n(8), 1.2, (at, vx, vy, vz) -> {
				int life = (int) between(6, 12);
				Particle p = dust(client, at, between(0.16, 0.24), life, BLACK);
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class PureWhiteAura extends DyeFx {
		static final PureWhiteAura FX = new PureWhiteAura();
		private static final int WHITE = 0xFFFFFF, CREAM = 0xF6F4EC, SILVER = 0xCDD0DA;
		private static final int[] DUST = {WHITE, WHITE, CREAM, SILVER}, MOTES = {WHITE, CREAM};

		private TextureAtlasSprite glow;

		private PureWhiteAura() {
			super(1.4);
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			glow = sprite(client, ParticleTypes.GLOW, at);
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int i = n(7 * e); i > 0; i--) {
				double a = angle(), r = between(1.25, 1.6), h = between(0.5, 0.9);
				int life = until(tick, between(20, 26)), c = pick(DUST);
				swirl(dust(client, ringPoint(center, a, r, h), between(0.06, 0.1), life, c), life, a, r, h, 0.09, 0.05);
			}
			for (int i = n(2.5 * e); i > 0; i--) {
				double a = angle(), r = between(1.2, 1.5), h = between(0.6, 1.0);
				int life = until(tick, between(18, 24));
				Bit b = swirl(make(client, ParticleTypes.END_ROD, ringPoint(center, a, r, h), 0.06, life, WHITE), life, a, r, h, 0.09, 0.055);
				if (b != null) b.tang = 1.8;
			}
			for (int i = n(1 * e); i > 0; i--) {
				double a = angle(), r = between(2.0, 2.5), h = between(1.2, 2.0);
				int life = until(tick, between(16, 22));
				swirl(makeHeld(client, glow, ringPoint(center, a, r, h), 0.1, life, pick(MOTES)), life, a, r, h, 0.03, 0.005);
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.04, 0.08, 1.6, 0.01, 0.04, 0.93, 8, 12, 0.005);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(3), 1, (at, vx, vy, vz) -> {
				Particle p = make(client, ParticleTypes.CLOUD, at, between(0.22, 0.32), 9, WHITE);
				if (p != null) fx.free(p, 9, at, vx, 0.02, vz, 0.93).alpha = 0.45f;
			});
			fx.shed(n(7), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 12);
				Particle p = make(client, ParticleTypes.END_ROD, at, 0.06, life, WHITE);
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class ChocolateAura extends DyeFx {
		static final ChocolateAura FX = new ChocolateAura();
		private static final int MILK = 0x965F37, DARK = 0x5C3720, COCOA = 0x3C2314, GOLD = 0xFFC83C, GOLD_LIGHT = 0xFFEB8C;
		private static final int[] RIBBONS = {MILK, DARK, COCOA}, BLOBS = {DARK, COCOA}, DRIPS = {DARK, MILK}, SPARKS = {GOLD, GOLD_LIGHT};

		private TextureAtlasSprite drip, splash;

		private ChocolateAura() {
			super(1.4);
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			drip = sprite(client, ParticleTypes.FALLING_WATER, at);
			splash = sprite(client, ParticleTypes.SPLASH, at);
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int k = 0; k < RIBBONS.length; k++)
				for (int i = n(2.6 * e); i > 0; i--) {
					double a = k * Math.PI * 2 / 3 + between(-0.2, 0.2), r = between(1.3, 1.5), h = between(0.45, 0.6);
					int life = until(tick, between(22, 28));
					swirl(dust(client, ringPoint(center, a, r, h), between(0.08, 0.11), life, RIBBONS[k]), life, a, r, h, 0.09, 0.055);
				}
			for (int i = n(1 * e); i > 0; i--) {
				double a = angle(), r = between(1.3, 1.5), h = between(0.45, 0.6);
				int life = until(tick, between(14, 20));
				swirl(dust(client, ringPoint(center, a, r, h), between(0.16, 0.22), life, pick(BLOBS)), life, a, r, h, 0.09, 0.055);
			}
			for (int i = n(1.2 * e); i > 0; i--) {
				double a = angle(), r = between(1.3, 1.5), h = between(0.6, 1.4);
				int life = until(tick, between(4, 8));
				swirl(make(client, ParticleTypes.FIREWORK, ringPoint(center, a, r, h), 0.05, life, pick(SPARKS)), life, a, r, h, 0.09, 0.055);
			}
			for (int i = n(2.5 * e); i > 0; i--) {
				Vec3 at = ringPoint(center, angle(), between(1.9, 2.6), between(2.2, 2.6));
				int life = until(tick, between(22, 30));
				Particle p = makeHeld(client, drip, at, 0.07, life, pick(DRIPS));
				if (p != null) fx.free(p, life, at, 0, -0.02, 0, 0.99).gravity = 0.012;
			}
			for (int i = n(1.2 * e); i > 0; i--) {
				Vec3 at = ringPoint(center, angle(), between(1.9, 2.6), 0.1);
				int life = until(tick, between(6, 9));
				Particle p = makeHeld(client, splash, at, 0.08, life, pick(DRIPS));
				if (p != null) fx.free(p, life, at, 0, between(0.04, 0.08), 0, 0.95).gravity = 0.03;
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.03, 0.06, 1.4, 0.03, 0.06, 0.94, 10, 15, 0.035);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(5), 1.2, (at, vx, vy, vz) -> {
				int life = (int) between(9, 13);
				Particle p = makeHeld(client, splash, at, 0.09, life, pick(DRIPS));
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.94).gravity = 0.04;
			});
			fx.shed(n(4), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 10);
				Particle p = make(client, ParticleTypes.FIREWORK, at, 0.07, life, pick(SPARKS));
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class BingoBlueAura extends DyeFx {
		static final BingoBlueAura FX = new BingoBlueAura();
		private static final int BLUE = 0x283CC8, DEEP = 0x141E8C, LIGHT = 0x7896FF, WHITE = 0xFFFFFF, GOLD = 0xFFC83C;
		private static final int[] DUST = {BLUE, DEEP, LIGHT}, NOTES = {LIGHT, WHITE}, SPARKS = {LIGHT, WHITE, BLUE};

		private TextureAtlasSprite glow;
		private final TextureAtlasSprite[] numbers = new TextureAtlasSprite[10];
		private final List<Bit> balls = new ArrayList<>();

		private BingoBlueAura() {
			super(1.4);
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			glow = sprite(client, ParticleTypes.GLOW, at);
			try {
				var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
				for (int i = 0; i < 10; i++) {
					TextureAtlasSprite s = atlas.getSprite(Identifier.fromNamespaceAndPath("dyeluxe", "num_" + (i + 1)));
					numbers[i] = s == atlas.missingSprite() ? null : s;
				}
			} catch (RuntimeException ignored) {
			}
		}

		@Override
		void reset() {
			balls.clear();
		}

		private TextureAtlasSprite number() {
			return numbers[RANDOM.nextInt(numbers.length)];
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick == 3)
				for (int k = 0; k < 5; k++) {
					double a = k * Math.PI * 2 / 5, r = 2.1, h = 1.5;
					int life = BURST_AT - tick + 12;
					Bit b = swirl(makeHeld(client, glow, ringPoint(center, a, r, h), 0.14, life, WHITE), life, a, r, h, 0.05, 0);
					if (b != null) {
						b.tang = 1.6;
						balls.add(b);
					}
				}
			for (int k = 0; k < balls.size(); k++) {
				Bit b = balls.get(k);
				if (!b.flung) b.h = 1.0 + 0.9 * Math.abs(Math.sin((tick + 1) * 0.22 + k * 1.9));
			}
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int i = n(7 * e); i > 0; i--) {
				double a = angle(), r = between(1.25, 1.6), h = between(0.5, 0.9);
				int life = until(tick, between(20, 26));
				swirl(dust(client, ringPoint(center, a, r, h), between(0.07, 0.11), life, pick(DUST)), life, a, r, h, 0.09, 0.05);
			}
			for (int i = n(0.3 * e); i > 0; i--) {
				double a = angle(), r = between(1.3, 1.6), h = between(0.5, 0.9);
				int life = until(tick, between(18, 24));
				swirl(makeHeld(client, number(), ringPoint(center, a, r, h), 0.2, life, GOLD), life, a, r, h, 0.09, 0.05);
			}
			if (tick % 4 == 0) {
				List<Bit> live = balls.stream().filter(b -> b.particle.isAlive() && !b.flung).toList();
				if (!live.isEmpty()) {
					Bit b = live.get(RANDOM.nextInt(live.size()));
					Vec3 at = ringPoint(center, b.a, b.r, b.h + 0.2);
					Particle p = make(client, ParticleTypes.NOTE, at, 0.09, 14, pick(NOTES));
					if (p != null) fx.free(p, 14, at, 0, 0.035, 0, 0.95);
				}
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.04, 0.07, 1.8, 0.01, 0.04, 0.93, 8, 12, 0.005);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(6), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 11);
				Particle p = make(client, ParticleTypes.FIREWORK, at, 0.07, life, pick(SPARKS));
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
			fx.shed(n(0.8), 0.8, (at, vx, vy, vz) -> {
				Particle p = make(client, ParticleTypes.NOTE, at, 0.09, 12, pick(NOTES));
				if (p != null) fx.free(p, 12, at, vx, 0.05, vz, 0.93);
			});
			fx.shed(n(0.3), 1.2, (at, vx, vy, vz) -> {
				int life = (int) between(8, 12);
				Particle p = makeHeld(client, number(), at, 0.2, life, GOLD);
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class ArchfiendAura extends DyeFx {
		static final ArchfiendAura FX = new ArchfiendAura();
		private static final int PURPLE = 0xAA00AA, MAGENTA = 0xC83CC8, VIOLET = 0x780096, CRIMSON = 0xAA0000, SCARLET = 0xE12323;
		private static final int[] MAGIC = {PURPLE, MAGENTA, VIOLET}, STARS = {PURPLE, MAGENTA}, SWEEPS = {CRIMSON, SCARLET}, END_STARS = {PURPLE, MAGENTA, CRIMSON};

		private TextureAtlasSprite seven;
		private double ringA;
		private final List<Bit> sevens = new ArrayList<>();

		private ArchfiendAura() {
			super(1.4);
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			seven = modSprite(client, "num_7");
		}

		@Override
		void reset() {
			ringA = 0;
			sevens.clear();
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			ringA += 0.035 * (1 + Math.max(0, tick - 25) * 0.09);
			if (tick >= 4 && tick <= 28 && tick % 4 == 0) {
				int k = tick / 4 - 1;
				double a = ringA + k * Math.PI * 2 / 7;
				int life = BURST_AT - tick + 12;
				Bit b = swirl(makeHeld(client, seven, ringPoint(center, a, 1.9, 1.45), 0.26, life, PURPLE), life, a, 1.9, 1.45, 0.035, 0);
				if (b != null) {
					b.tang = 2;
					sevens.add(b);
				}
				Vec3 at = ringPoint(center, a, 1.9, 1.45);
				for (int i = 0; i < 7; i++) {
					Vec3 d = unit();
					double s = between(0.04, 0.08);
					int starLife = (int) between(6, 10);
					Particle p = make(client, ParticleTypes.CRIT, at, 0.07, starLife, pick(STARS));
					if (p != null) fx.free(p, starLife, at, d.x * s, d.y * s, d.z * s, 0.86);
				}
			}
			for (int k = 0; k < sevens.size(); k++) {
				Bit b = sevens.get(k);
				if (!b.flung) b.h = 1.45 + 0.06 * Math.sin((tick + 1) * 0.3 + k);
			}
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int i = n(5.5 * e); i > 0; i--) {
				double a = angle(), r = between(1.25, 1.6), h = between(0.5, 0.9);
				int life = until(tick, between(18, 24));
				swirl(make(client, ParticleTypes.WITCH, ringPoint(center, a, r, h), between(0.07, 0.1), life, pick(MAGIC)), life, a, r, h, 0.08, 0.05);
			}
			if (tick >= 4) {
				double a = lookAngle(client) + between(-1.1, 1.1), r = between(2.1, 2.4), h = between(1.2, 1.8);
				Bit b = swirl(make(client, ParticleTypes.SWEEP_ATTACK, ringPoint(center, a, r, h), 0.75, 8, pick(SWEEPS)), 8, a, r, h, 0.12, 0);
				if (b != null) b.tang = 1.2;
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.04, 0.07, 1.6, 0.02, 0.05, 0.93, 8, 12, 0.005);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(7), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 11);
				Particle p = make(client, ParticleTypes.CRIT, at, 0.07, life, pick(END_STARS));
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class SangriaAura extends DyeFx {
		static final SangriaAura FX = new SangriaAura();
		private static final int SANGRIA = 0xD40808, WINE = 0x960A16, DEEP = 0x5F040E, LIGHT = 0xFF4646, DARK = 0xB4001E;
		private static final int[] SWIRLS = {SANGRIA, LIGHT, DARK}, PUFF = {SANGRIA, WINE}, END_SWIRLS = {SANGRIA, LIGHT};

		private TextureAtlasSprite drip;

		private SangriaAura() {
			super(1.4);
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			drip = sprite(client, ParticleTypes.FALLING_WATER, at);
		}

		private static Particle potion(Minecraft client, Vec3 at, double size, int life, int color) {
			return make(client, SpellParticleOption.create(ParticleTypes.EFFECT, color, 1f), at, size, life, color);
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int i = n(7 * e); i > 0; i--) {
				double off = between(-0.3, 0.5), k = (off + 0.3) / 0.8, a = angle(), r = RADIUS + off, h = between(0.5, 1.2);
				int life = until(tick, between(18, 26)), color = k < 0.33 ? SANGRIA : k < 0.66 ? WINE : DEEP;
				Bit b = swirl(make(client, ParticleTypes.CLOUD, ringPoint(center, a, r, h), between(0.18, 0.3), life, color), life, a, r, h, 0.06, 0.02);
				if (b != null) b.alpha = 0.45f;
			}
			for (int i = n(4 * e); i > 0; i--) {
				double a = angle(), r = between(1.3, 1.7), h = between(0.5, 0.9);
				int life = until(tick, between(18, 24));
				Bit b = swirl(potion(client, ringPoint(center, a, r, h), between(0.08, 0.1), life, pick(SWIRLS)), life, a, r, h, 0.08, 0.05);
				if (b != null) b.shrink = 0.986;
			}
			for (int i = n(1.2 * e); i > 0; i--) {
				Vec3 at = ringPoint(center, angle(), between(1.1, 1.6), between(2.4, 2.8));
				int life = until(tick, between(12, 18));
				Particle p = makeHeld(client, drip, at, 0.07, life, SANGRIA);
				if (p != null) fx.free(p, life, at, 0, -0.02, 0, 0.98).gravity = 0.03;
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.04, 0.07, 2, 0.01, 0.03, 0.92, 8, 12, 0);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(3), 1, (at, vx, vy, vz) -> {
				Particle p = make(client, ParticleTypes.CLOUD, at, between(0.22, 0.32), 9, pick(PUFF));
				if (p != null) fx.free(p, 9, at, vx, 0.02, vz, 0.93).alpha = 0.4f;
			});
			fx.shed(n(6), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(7, 11);
				Particle p = potion(client, at, 0.09, life, pick(END_SWIRLS));
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class CeladonAura extends DyeFx {
		static final CeladonAura FX = new CeladonAura();
		private static final int LIGHT = 0xD6F0D6, CELADON = 0xACE1AF, DEEP = 0x78AF80, SHINE = 0xECFFEE;
		private static final int[] GLINTS = {SHINE, LIGHT}, SPARKS = {CELADON, DEEP}, PUFF = {LIGHT, SHINE};

		private TextureAtlasSprite glow;

		private CeladonAura() {
			super(1.4);
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			glow = sprite(client, ParticleTypes.GLOW, at);
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick >= BURST_AT || e <= 0.02) return;
			for (int i = n(8 * e); i > 0; i--) {
				double off = between(-0.3, 0.6), k = (off + 0.3) / 0.9, a = angle(), r = RADIUS + off, h = HEIGHT + between(-0.4, 0.7);
				int life = until(tick, between(18, 26)), color = k < 0.33 ? LIGHT : k < 0.66 ? CELADON : DEEP;
				Bit b = swirl(make(client, ParticleTypes.CLOUD, ringPoint(center, a, r, h), between(0.18, 0.3), life, color), life, a, r, h, 0.05, 0.005);
				if (b != null) b.alpha = 0.45f;
			}
			for (int i = n(1.8 * e); i > 0; i--) {
				double a = angle(), r = RADIUS + between(-0.2, 0.4), h = HEIGHT + between(-0.3, 0.9);
				int life = (int) between(5, 9);
				swirl(makeHeld(client, glow, ringPoint(center, a, r, h), between(0.06, 0.08), life, pick(GLINTS)), life, a, r, h, 0.05, 0);
			}
			for (int i = n(1.2 * e); i > 0; i--) {
				Vec3 at = ringPoint(center, angle(), RADIUS + between(-0.2, 0.3), HEIGHT - 0.2);
				int life = until(tick, between(12, 18));
				Particle p = make(client, ParticleTypes.FIREWORK, at, 0.07, life, pick(SPARKS));
				if (p != null) fx.free(p, life, at, 0, 0.03, 0, 0.98);
			}
		}

		@Override
		void fling(Vec3 center) {
			fx.fling(center, 0.04, 0.07, 2, 0.01, 0.03, 0.92, 8, 12, 0);
		}

		@Override
		void shed(Minecraft client) {
			fx.shed(n(3), 1, (at, vx, vy, vz) -> {
				Particle p = make(client, ParticleTypes.CLOUD, at, between(0.22, 0.32), 9, pick(PUFF));
				if (p != null) fx.free(p, 9, at, vx, 0.02, vz, 0.93).alpha = 0.4f;
			});
			fx.shed(n(5), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 10);
				Particle p = makeHeld(client, glow, at, 0.07, life, pick(GLINTS));
				if (p != null) fx.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class IcebergAura {
		private static final double INTENSITY = 1.4;
		private static final int BLOW_AT = 33, LAST_TICK = 50;
		private static final int WHITE_MIST = 0xECF6FF, PALE_MIST = 0xB0D8F6, BLUE_MIST = 0x6EA5E1;
		private static final int SNOW = 0xECF6FF, ICE = 0xA8DAF4, PUFF = 0xF0F8FF;
		private static final int[] STARS = {0x96CDFA, 0x5A96E1};

		private static final RingFx FX = new RingFx();
		private static int tick = -1;

		private IcebergAura() {}

		static void start() {
			stop();
			tick = 0;
			step();
		}

		static void tick() {
			if (tick < 0) return;
			tick++;
			if (tick > LAST_TICK) {
				stop();
				return;
			}
			step();
		}

		static void stop() {
			FX.clear();
			tick = -1;
		}

		private static void step() {
			Minecraft client = Minecraft.getInstance();
			net.minecraft.world.entity.Entity player = Auras.target();
			if (player == null || client.level == null) {
				stop();
				return;
			}
			Vec3 center = Auras.center(player);
			double floor = center.y + 0.1;
			double e = totemCurve(tick);

			if (tick < BLOW_AT && e > 0.02) {
				for (int i = n(8 * e, INTENSITY); i > 0; i--) {
					double off = between(-0.3, 0.6), a = angle(), r = RADIUS + off, h = HEIGHT + between(-0.4, 0.6);
					double k = (off + 0.3) / 0.9;
					int color = k < 0.33 ? WHITE_MIST : k < 0.66 ? PALE_MIST : BLUE_MIST;
					int life = until(tick, between(18, 26));
					Particle p = make(client, ParticleTypes.CLOUD, ringPoint(center, a, r, h), between(0.18, 0.3), life, color);
					if (p == null) continue;
					Bit b = FX.ride(p, Mode.SWIRL, life, a, r, h);
					b.spin = 0.05;
					b.climb = 0.004;
					b.alpha = 0.42f;
				}
				for (int i = n(2 * e, INTENSITY); i > 0; i--) {
					Vec3 at = ringPoint(center, angle(), RADIUS + between(-0.3, 0.4), between(2.0, 2.6));
					int life = until(tick, between(18, 26));
					Particle p = make(client, ParticleTypes.FIREWORK, at, 0.06, life, RANDOM.nextBoolean() ? SNOW : ICE);
					if (p != null) FX.free(p, life, at, 0, -0.045, 0, 1);
				}
				for (int i = n(1.2 * e, INTENSITY); i > 0; i--) {
					Vec3 at = ringPoint(center, angle(), RADIUS + between(-0.2, 0.3), HEIGHT - 0.3);
					int life = until(tick, between(10, 16));
					Particle p = make(client, ParticleTypes.END_ROD, at, 0.07, life, STARS[RANDOM.nextInt(STARS.length)]);
					if (p != null) FX.free(p, life, at, 0, 0.035, 0, 0.98);
				}
			}

			FX.windUp(tick);
			if (tick == BLOW_AT) FX.fling(center, 0.04, 0.07, 2, 0.01, 0.03, 0.92, 8, 12, 0);
			if (tick >= BLOW_AT && tick < BLOW_AT + SHED_TICKS) shed(client);
			FX.update(center, floor);
		}

		private static void shed(Minecraft client) {
			FX.shed(n(3, INTENSITY), 1, (at, vx, vy, vz) -> {
				Particle p = make(client, ParticleTypes.CLOUD, at, between(0.22, 0.32), 9, PUFF);
				if (p != null) FX.free(p, 9, at, vx, 0.02, vz, 0.93).alpha = 0.4f;
			});
			FX.shed(n(6.5, INTENSITY), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 11);
				Particle p = make(client, ParticleTypes.FIREWORK, at, between(0.06, 0.09), life, RANDOM.nextBoolean() ? SNOW : ICE);
				if (p != null) FX.free(p, life, at, vx, vy, vz, 0.93);
			});
		}
	}

	static final class AquamarineAura {
		private static final double INTENSITY = 1.4;
		private static final int BURST_AT = 33, LAST_TICK = 50;
		private static final int AQUA = 0x7FFFD4, TEAL = 0x40C8B4, SEA = 0x2896A5, FOAM = 0xE6FFFA, WATER = 0x5A96FF;
		private static final int[] SPOUT = {AQUA, TEAL, SEA, FOAM};

		private static final RingFx FX = new RingFx();
		private static int tick = -1;
		private static TextureAtlasSprite bubble;

		private AquamarineAura() {}

		static void start() {
			stop();
			tick = 0;
			Minecraft client = Minecraft.getInstance();
			if (Auras.target() != null) bubble = spriteOf(client, ParticleTypes.BUBBLE, Auras.target().position());
			step();
		}

		static void tick() {
			if (tick < 0) return;
			tick++;
			if (tick > LAST_TICK) {
				stop();
				return;
			}
			step();
		}

		static void stop() {
			FX.clear();
			tick = -1;
		}

		private static void step() {
			Minecraft client = Minecraft.getInstance();
			net.minecraft.world.entity.Entity player = Auras.target();
			if (player == null || client.level == null) {
				stop();
				return;
			}
			Vec3 center = Auras.center(player);
			double floor = center.y + 0.1;
			double e = totemCurve(tick);

			if (tick < BURST_AT && e > 0.02) {
				for (int i = n(7 * e, INTENSITY); i > 0; i--) {
					double a = angle(), r = between(1.1, 1.4), h = between(0.5, 0.8);
					int life = until(tick, between(20, 28)), color = SPOUT[RANDOM.nextInt(SPOUT.length)];
					Particle p = make(client, new DustParticleOptions(color, 1f), ringPoint(center, a, r, h), between(0.08, 0.12), life, color);
					if (p == null) continue;
					spiral(FX.ride(p, Mode.SWIRL, life, a, r, h), 0.12, 0.06);
				}
				for (int i = n(2 * e, INTENSITY); i > 0; i--) {
					double a = angle(), r = between(1.0, 1.3), h = between(0.5, 0.8);
					int life = until(tick, between(16, 24));
					Particle p = makeHeld(client, bubble, ringPoint(center, a, r, h), 0.06, life, 0xFFFFFF);
					if (p == null) continue;
					spiral(FX.ride(p, Mode.SWIRL, life, a, r, h), 0.12, 0.07);
				}
				for (int i = n(1 * e, INTENSITY); i > 0; i--) {
					Vec3 at = ringPoint(center, angle(), between(0.9, 1.3), between(2.4, 2.8));
					int life = until(tick, between(12, 18));
					Particle p = make(client, ParticleTypes.FALLING_WATER, at, 0.06, life, WATER);
					if (p != null) FX.free(p, life, at, 0, -0.02, 0, 0.98).gravity = 0.03;
				}
			}

			FX.windUp(tick);
			if (tick == BURST_AT) FX.fling(center, 0.03, 0.06, 1, 0.02, 0.07, 0.95, 10, 15, 0.025);
			if (tick >= BURST_AT && tick < BURST_AT + SHED_TICKS) shed(client);
			FX.update(center, floor);
		}

		private static void shed(Minecraft client) {
			FX.shed(n(6, INTENSITY), 1.2, (at, vx, vy, vz) -> {
				int life = (int) between(9, 13);
				Particle p = make(client, ParticleTypes.SPLASH, at, 0.09, life, RANDOM.nextBoolean() ? WATER : FOAM);
				if (p != null) FX.free(p, life, at, vx, vy, vz, 0.94).gravity = 0.04;
			});
			FX.shed(n(3, INTENSITY), 1, (at, vx, vy, vz) -> {
				int life = (int) between(6, 10);
				Particle p = make(client, ParticleTypes.FIREWORK, at, 0.07, life, RANDOM.nextBoolean() ? FOAM : AQUA);
				if (p != null) FX.free(p, life, at, vx, 0.02, vz, 0.92);
			});
		}

		private static void spiral(Bit b, double spin, double climb) {
			b.spin = spin;
			b.climb = climb;
		}
	}

	static final class PeriwinkleAura {
		private static final double INTENSITY = 1.4;
		private static final int BURST_AT = 33, LAST_TICK = 50;
		private static final int PERI = 0xCCCCFF, PERI_DEEP = 0x9696EB, LAVENDER = 0xB9A5F5, PALE = 0xEEEEFF;
		private static final int[] GLYPH_COLORS = {PERI, LAVENDER, PALE}, RING_COLORS = {PERI_DEEP, PERI}, SPARK_COLORS = {PERI, PALE};

		private static final RingFx FX = new RingFx();
		private static int tick = -1;

		private PeriwinkleAura() {}

		static void start() {
			stop();
			tick = 0;
			step();
		}

		static void tick() {
			if (tick < 0) return;
			tick++;
			if (tick > LAST_TICK) {
				stop();
				return;
			}
			step();
		}

		static void stop() {
			FX.clear();
			tick = -1;
		}

		private static void step() {
			Minecraft client = Minecraft.getInstance();
			net.minecraft.world.entity.Entity player = Auras.target();
			if (player == null || client.level == null) {
				stop();
				return;
			}
			Vec3 center = Auras.center(player);
			double floor = center.y + 0.1;
			double e = totemCurve(tick);

			if (tick < BURST_AT && e > 0.02) {
				for (int i = n(8.5 * e, INTENSITY); i > 0; i--) {
					double a = angle(), r = between(1.4, 1.8), h = between(0.5, 0.9);
					int life = until(tick, between(18, 24));
					Particle p = make(client, ParticleTypes.ENCHANT, ringPoint(center, a, r, h), between(0.06, 0.08), life,
							GLYPH_COLORS[RANDOM.nextInt(GLYPH_COLORS.length)]);
					if (p == null) continue;
					Bit b = FX.ride(p, Mode.SWIRL, life, a, r, h);
					b.spin = 0.07;
					b.climb = 0.045;
					b.shrink = 0.985;
				}
				for (int i = n(4.5 * e, INTENSITY); i > 0; i--) {
					double a = angle(), r = RADIUS + between(-0.12, 0.12), h = HEIGHT + between(-0.1, 0.1);
					int life = until(tick, between(14, 20)), color = RING_COLORS[RANDOM.nextInt(RING_COLORS.length)];
					Particle p = make(client, new DustParticleOptions(color, 1f), ringPoint(center, a, r, h), between(0.08, 0.11), life, color);
					if (p == null) continue;
					Bit b = FX.ride(p, Mode.SWIRL, life, a, r, h);
					b.spin = 0.04;
					b.tang = 2.2;
				}
			}

			FX.windUp(tick);
			if (tick == BURST_AT) FX.fling(center, 0.04, 0.07, 1.4, 0.02, 0.06, 0.92, 8, 12, 0);
			if (tick >= BURST_AT && tick < BURST_AT + SHED_TICKS) FX.shed(n(8.5, INTENSITY), 1.6, (at, vx, vy, vz) -> {
				int life = (int) between(6, 12);
				Particle p = make(client, ParticleTypes.END_ROD, at, 0.06, life, SPARK_COLORS[RANDOM.nextInt(SPARK_COLORS.length)]);
				if (p != null) FX.free(p, life, at, vx, vy, vz, 0.93);
			});
			FX.update(center, floor);
		}
	}

	static final class SketchAura extends DyeFx {
		static final int RING = 0, ARMS = 1, TILT = 2, RISE = 3, RAIN = 4, HALO = 5;

		static final Look GENERIC = Look.seq("generic", 8, true, false), GLITTER = Look.seq("glitter", 8, true, true),
				SPARK = Look.seq("spark", 8, true, true), SPELL = Look.seq("spell", 8, true, false), EFFECT = Look.seq("effect", 8, true, false),
				SWEEP = Look.seq("sweep", 8, false, false), EXPLODE = Look.seq("explosion", 16, false, true),
				DETECT = Look.seq("trial_spawner_detection", 5, false, true), SPLASH = Look.seq("splash", 4, false, false),
				GOLDHEART = Look.seq("goldheart", 3, false, true), LEAF = Look.vary("dyeluxe", "leaf_bright", 12, false),
				CHERRY = Look.vary("minecraft", "cherry", 12, false), SGA = Look.glyphs(), GLINT = Look.one("glint", false),
				GLOW = Look.one("glow", true), COPPER_FIRE = Look.one("copper_fire_flame", true), FIRE = Look.one("flame", true),
				LAVA = Look.one("lava", true), VAULT = Look.one("vault_connection", true), ENCH = Look.one("enchanted_hit", false),
				CRIT = Look.one("critical_hit", false), OMINOUS = Look.one("ominous_spawning", true), DRIP_FALL = Look.one("drip_fall", false),
				DRIP_LAND = Look.one("drip_land", false), FLASH = Look.one("flash", true);

		private final List<L> layers;
		private final Fling fling;
		private final List<Sh> sheds;
		private final List<Fin> finale;

		SketchAura(List<L> layers, Fling fling, List<Sh> sheds, List<Fin> finale) {
			super(1.4);
			this.layers = layers;
			this.fling = fling;
			this.sheds = sheds;
			this.finale = finale;
		}

		@Override
		void prepare(Minecraft client, Vec3 at) {
			for (L l : layers) l.look.resolve(client);
			for (Sh s : sheds) s.look.resolve(client);
			for (Fin f : finale) f.look.resolve(client);
		}

		@Override
		void spawn(Minecraft client, Vec3 center, double e) {
			if (tick == BURST_AT)
				for (Fin f : finale)
					for (int i = 0; i < f.n; i++) {
						Vec3 at = ringPoint(center, angle(), between(f.r0, f.r1), between(f.y0, f.y1));
						Particle p = particle(client, f.look, at, between(f.size0, f.size1), f.life, pick(f.cols));
						if (p != null) fade(fx.free(p, f.life, at, 0, f.vy, 0, 0.9), f.alpha);
					}
			if (tick >= BURST_AT || e <= 0.02) return;
			double boost = 1 + Math.max(0, tick - 25) * 0.09;
			for (L l : layers) layer(client, center, e, l, boost);
		}

		private void layer(Minecraft client, Vec3 center, double e, L l, double boost) {
			if (l.kind == HALO) {
				if (tick % l.every != 0) return;
				for (int j = 0; j < l.count; j++) {
					double a = j * Math.PI * 2 / l.count + tick * 0.13, r = between(l.r0, l.r1), h = l.y0;
					int life = until(tick, between(l.life0, l.life1));
					fade(swirl(particle(client, l.look, ringPoint(center, a, r, h), between(l.size0, l.size1), life, pick(l.cols)), life, a, r, h, l.spin, l.climb), l.alpha);
				}
				return;
			}
			for (int i = n(l.n * e); i > 0; i--) {
				int life = until(tick, between(l.life0, l.life1)), c = pick(l.cols);
				double size = between(l.size0, l.size1);
				switch (l.kind) {
					case RING, ARMS -> {
						double a = l.kind == RING ? angle()
								: RANDOM.nextInt(l.count) * Math.PI * 2 / l.count + l.phase + tick * l.spin * boost + between(-l.jit, l.jit);
						double r = between(l.r0, l.r1), h = between(l.y0, l.y1);
						Bit b = swirl(particle(client, l.look, ringPoint(center, a, r, h), size, life, c), life, a, r, h, l.kind == RING ? l.spin : l.own, l.climb);
						if (b != null) {
							b.shrink = l.shrink;
							b.tang = l.tang;
							fade(b, l.alpha);
						}
					}
					case TILT -> {
						double a = angle(), r = between(l.r0, l.r1), yaw = l.yaws[RANDOM.nextInt(l.yaws.length)];
						Bit b = swirl(particle(client, l.look, tiltPoint(center, a, r, l.cy, l.tilt, yaw), size, life, c), life, a, r, l.cy, l.spin, 0);
						if (b != null) {
							b.tilted = true;
							b.tilt = l.tilt;
							b.yaw = yaw;
							b.tang = l.tang;
							fade(b, l.alpha);
						}
					}
					default -> {
						double a = angle();
						Vec3 at = ringPoint(center, a, between(l.r0, l.r1), between(l.y0, l.y1));
						Particle p = particle(client, l.look, at, size, life, c);
						if (p == null) continue;
						Bit b = fx.free(p, life, at, Math.cos(a) * l.out, l.kind == RAIN ? -l.v : l.v, Math.sin(a) * l.out, l.friction);
						b.gravity = l.gravity;
						fade(b, l.alpha);
					}
				}
			}
		}

		@Override
		void fling(Vec3 center) {
			Fling f = fling;
			fx.fling(center, f.out0(), f.out1(), f.tang(), f.up0(), f.up1(), f.friction(), f.life0(), f.life1(), f.gravity());
		}

		@Override
		void shed(Minecraft client) {
			for (Sh s : sheds)
				fx.shed(n(s.n), s.carry, (at, vx, vy, vz) -> {
					int life = (int) between(s.life0, s.life1);
					Particle p = particle(client, s.look, at, between(s.size0, s.size1), life, pick(s.cols));
					if (p == null) return;
					Bit b = fx.free(p, life, at, vx, Double.isNaN(s.vy) ? vy : s.vy, vz, 0.93);
					b.gravity = s.gravity;
					fade(b, s.alpha);
				});
		}

		private static Bit fade(Bit b, double alpha) {
			if (b != null && alpha > 0) b.alpha = (float) alpha;
			return b;
		}

		static Particle particle(Minecraft client, Look look, Vec3 at, double size, int life, int rgb) {
			if (client.level == null || look.frames.length == 0) return null;
			TextureAtlasSprite[] f = look.vary ? new TextureAtlasSprite[] {look.frames[RANDOM.nextInt(look.frames.length)]} : look.frames;
			SketchParticle p = new SketchParticle(client.level, at, f, look.bright);
			Auras.add(client, p);
			p.setParticleSpeed(0, 0, 0);
			p.setLifetime(life + 2);
			setQuadSize(p, (float) size);
			p.setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
			return p;
		}

		static L lay(int kind, Look look, int... cols) {
			return new L(kind, look, cols);
		}

		static Sh sh(double n, Look look, int... cols) {
			return new Sh(n, look, cols);
		}

		static Fin fin(int n, Look look, int... cols) {
			return new Fin(n, look, cols);
		}

		record Fling(double out0, double out1, double tang, double up0, double up1, double friction, int life0, int life1, double gravity) {}

		static final class Look {
			final String ns;
			final String[] names;
			final boolean vary, bright;
			TextureAtlasSprite[] frames = new TextureAtlasSprite[0];

			private Look(String ns, boolean vary, boolean bright, String... names) {
				this.ns = ns;
				this.vary = vary;
				this.bright = bright;
				this.names = names;
			}

			static Look seq(String base, int k, boolean reverse, boolean bright) {
				String[] n = new String[k];
				for (int i = 0; i < k; i++) n[i] = base + "_" + (reverse ? k - 1 - i : i);
				return new Look("minecraft", false, bright, n);
			}

			static Look vary(String ns, String base, int k, boolean bright) {
				String[] n = new String[k];
				for (int i = 0; i < k; i++) n[i] = base + "_" + i;
				return new Look(ns, true, bright, n);
			}

			static Look glyphs() {
				String[] n = new String[26];
				for (int i = 0; i < 26; i++) n[i] = "sga_" + (char) ('a' + i);
				return new Look("minecraft", true, true, n);
			}

			static Look one(String name, boolean bright) {
				return new Look("minecraft", false, bright, name);
			}

			void resolve(Minecraft client) {
				try {
					var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
					List<TextureAtlasSprite> out = new ArrayList<>();
					for (String n : names) {
						TextureAtlasSprite s = atlas.getSprite(Identifier.fromNamespaceAndPath(ns, n));
						if (s != atlas.missingSprite()) out.add(s);
					}
					frames = out.toArray(new TextureAtlasSprite[0]);
				} catch (RuntimeException e) {
					frames = new TextureAtlasSprite[0];
				}
			}
		}

		static final class L {
			final int kind;
			final Look look;
			final int[] cols;
			double n, r0, r1, y0, y1, spin, climb, shrink = 1, tang, alpha = -1, own = 0.03, phase, jit, cy, tilt, v = 0.03, out, gravity, friction = 0.98;
			double life0 = 18, life1 = 26, size0 = 0.08, size1 = 0.11;
			double[] yaws = {0, 2.09, 4.19};
			int count = 1, every = 1;

			L(int kind, Look look, int[] cols) {
				this.kind = kind;
				this.look = look;
				this.cols = cols;
			}

			L n(double x) { n = x; return this; }
			L r(double a, double b) { r0 = a; r1 = b; return this; }
			L y(double a, double b) { y0 = a; y1 = b; return this; }
			L spin(double x) { spin = x; return this; }
			L climb(double x) { climb = x; return this; }
			L shrink(double x) { shrink = x; return this; }
			L tang(double x) { tang = x; return this; }
			L alpha(double x) { alpha = x; return this; }
			L own(double x) { own = x; return this; }
			L phase(double x) { phase = x; return this; }
			L jit(double x) { jit = x; return this; }
			L cy(double x) { cy = x; return this; }
			L tilt(double x) { tilt = x; return this; }
			L v(double x) { v = x; return this; }
			L out(double x) { out = x; return this; }
			L gravity(double x) { gravity = x; return this; }
			L friction(double x) { friction = x; return this; }
			L yaws(double... x) { yaws = x; return this; }
			L count(int x) { count = x; return this; }
			L every(int x) { every = x; return this; }
			L life(double a, double b) { life0 = a; life1 = b; return this; }
			L size(double a, double b) { size0 = a; size1 = b; return this; }
		}

		static final class Sh {
			final double n;
			final Look look;
			final int[] cols;
			double carry = 1.4, size0 = 0.06, size1 = 0.09, life0 = 6, life1 = 11, gravity, vy = Double.NaN, alpha = -1;

			Sh(double n, Look look, int[] cols) {
				this.n = n;
				this.look = look;
				this.cols = cols;
			}

			Sh carry(double x) { carry = x; return this; }
			Sh size(double a, double b) { size0 = a; size1 = b; return this; }
			Sh life(double a, double b) { life0 = a; life1 = b; return this; }
			Sh gravity(double x) { gravity = x; return this; }
			Sh vy(double x) { vy = x; return this; }
			Sh alpha(double x) { alpha = x; return this; }
		}

		static final class Fin {
			final int n;
			final Look look;
			final int[] cols;
			double size0, size1, r0 = 1.1, r1 = 1.5, y0 = 0.3, y1 = 1.6, alpha = -1, vy = 0.01;
			int life = 10;

			Fin(int n, Look look, int[] cols) {
				this.n = n;
				this.look = look;
				this.cols = cols;
			}

			Fin size(double a, double b) { size0 = a; size1 = b; return this; }
			Fin r(double a, double b) { r0 = a; r1 = b; return this; }
			Fin y(double a, double b) { y0 = a; y1 = b; return this; }
			Fin life(int x) { life = x; return this; }
			Fin alpha(double x) { alpha = x; return this; }
			Fin vy(double x) { vy = x; return this; }
		}

		static final class SketchParticle extends SingleQuadParticle {
			private final TextureAtlasSprite[] frames;
			private final boolean bright;

			SketchParticle(net.minecraft.client.multiplayer.ClientLevel level, Vec3 at, TextureAtlasSprite[] frames, boolean bright) {
				super(level, at.x, at.y, at.z, frames[0]);
				this.frames = frames;
				this.bright = bright;
				this.gravity = 0;
				this.hasPhysics = false;
			}

			void frame(int age, int life) {
				if (frames.length > 1) setSprite(frames[Math.min(frames.length - 1, age * frames.length / Math.max(1, life))]);
			}

			@Override
			protected Layer getLayer() {
				return Layer.TRANSLUCENT;
			}

			@Override
			protected int getLightCoords(float partial) {
				return bright ? 0xF000F0 : super.getLightCoords(partial);
			}
		}
	}

	static final class Sketches {
		private Sketches() {}

		static final SketchAura BONE = new SketchAura(
				List.of(lay(RING, GENERIC, 0xE8E0D0, 0xF8F4E8, 0xD2C8B4).n(9).r(1.25, 1.5).y(0.05, 0.8).spin(0.07).climb(0.06).life(18, 26).size(0.09, 0.12),
						lay(RING, CRIT, 0xFFFCF0).n(2.5).r(1.55, 1.7).y(0.05, 1.7).spin(-0.05).life(10, 14).size(0.07, 0.08)),
				new Fling(0.04, 0.07, 1.8, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0xFFFAEE, 0xE3DAC9).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura BRASS = new SketchAura(
				List.of(lay(RING, GLITTER, 0xCD873C, 0xEBB464, 0xAF6E2D).n(9).r(1.25, 1.5).y(0.05, 0.8).spin(0.08).climb(0.06).life(18, 26).size(0.08, 0.1),
						lay(RING, VAULT, 0xFFFFFF).n(1.6).r(1.25, 1.5).y(0.05, 0.8).spin(0.08).climb(0.06).life(18, 26).size(0.08, 0.1)),
				new Fling(0.04, 0.07, 2, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0xFFC878, 0xD69650).carry(1.7).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura BRICK_RED = new SketchAura(
				List.of(lay(RING, GENERIC, 0xCB4154, 0xAA2D3C, 0xE16469).n(7).r(1.3, 1.6).y(0.05, 0.8).spin(0.06).climb(0.06).life(18, 26).size(0.09, 0.12),
						lay(RISE, FIRE, 0xFFFFFF).n(1.1).r(1.2, 1.6).y(0.1, 0.9).v(0.05).life(10, 14).size(0.07, 0.09),
						lay(RISE, LAVA, 0xFFFFFF).n(0.4).r(1.1, 1.5).y(0.1, 0.6).v(0.12).gravity(0.012).life(14, 18).size(0.07, 0.09)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(6, FIRE, 0xFFFFFF).carry(1.4).size(0.06, 0.08).life(6, 11)),
				List.of());

		static final SketchAura BYZANTIUM = new SketchAura(
				List.of(lay(RING, SGA, 0x964687, 0xBE78AF, 0x702963).n(6).r(1.35, 1.6).y(0.05, 0.8).spin(0.06).climb(0.06).life(18, 26).size(0.08, 0.09),
						lay(RING, ENCH, 0xFFD764, 0xFFF0AA).n(1.6).r(1.35, 1.6).y(0.05, 1.7).spin(0.06).climb(0.01).life(8, 12).size(0.08, 0.1)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(8, SPARK, 0xFFD764, 0xBE78AF).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of(fin(4, FLASH, 0xC88CD2).size(0.3, 0.38).r(1.1, 1.5).y(0.3, 1.6).life(6).alpha(0.8)));

		static final SketchAura CARMINE = new SketchAura(
				List.of(lay(ARMS, GENERIC, 0x960018, 0xB90F28, 0x780012).n(8).r(1.3, 1.4).y(0, 0.08).spin(0.2).climb(0.088).count(3).jit(0.06).own(0.03).life(20, 24).size(0.09, 0.11),
						lay(ARMS, GLITTER, 0xFF5A64, 0xFF9696).n(2).r(1.3, 1.4).y(0, 0.08).spin(0.2).climb(0.088).count(3).jit(0.06).own(0.03).life(20, 24).size(0.06, 0.07),
						lay(ARMS, GLITTER, 0xFF5A64, 0xFF9696).n(2.2).r(0.9, 0.98).y(0, 0.08).spin(-0.24).climb(0.088).count(3).jit(0.06).own(0.03).phase(1.047198).life(20, 24).size(0.05, 0.06),
						lay(RING, GENERIC, 0x960018, 0xB90F28, 0x780012).n(2).r(1.3, 1.42).y(0.03, 0.08).spin(0.05).alpha(0.8).life(10, 14).size(0.07, 0.09),
						lay(RISE, DRIP_FALL, 0xAF0A23).n(0.7).r(1.25, 1.45).y(1.4, 1.65).v(0.03).gravity(0.03).life(18, 22).size(0.07, 0.09)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, GLITTER, 0xFF5A64, 0xB90F28).carry(1.6).size(0.06, 0.09).life(6, 11),
						sh(4, DRIP_LAND, 0xAF0A23).carry(1.4).size(0.08, 0.1).life(9, 13).gravity(0.04)),
				List.of());

		static final SketchAura CELESTE = new SketchAura(
				List.of(lay(RING, GENERIC, 0xB2FFFF, 0xE1FFFF, 0x96E1F0).n(7).r(1.3, 2.2).y(0.05, 1.7).spin(0.05).climb(0.005).alpha(0.45).life(18, 26).size(0.18, 0.3),
						lay(RISE, GLOW, 0xC8FFFF, 0xFFFFFF).n(2.2).r(1, 1.9).y(0.05, 0.8).v(0.035).life(18, 26).size(0.06, 0.08)),
				new Fling(0.04, 0.07, 1.6, 0.03, 0.06, 0.92, 8, 12, 0),
				List.of(sh(3, GENERIC, 0xE6FFFF).carry(1).size(0.22, 0.3).life(6, 11).vy(0.03).alpha(0.4),
						sh(5, GLOW, 0xC8FFFF).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura CYCLAMEN = new SketchAura(
				List.of(lay(RING, SPELL, 0xF56FA1, 0xFFA0C8, 0xD2467D).n(5).r(0.95, 1.2).y(0.05, 0.7).spin(0.08).climb(0.068).shrink(1.012).life(18, 26).size(0.09, 0.11),
						lay(RING, CHERRY, 0xFFFFFF).n(1.2).r(1, 1.3).y(0.05, 0.7).spin(0.08).climb(0.068).shrink(1.012).life(18, 26).size(0.08, 0.1)),
				new Fling(0.04, 0.07, 1.8, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(8, EFFECT, 0xFFAACD, 0xF56FA1).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of(fin(3, FLASH, 0xFF96C8).size(0.3, 0.36).r(1.1, 1.5).y(0.3, 1.6).life(6).alpha(0.7)));

		static final SketchAura DARK_PURPLE = new SketchAura(
				List.of(lay(RING, GENERIC, 0x301934, 0x462850).n(4).r(1.25, 1.55).y(0.05, 0.8).spin(0.08).climb(0.06).life(18, 26).size(0.1, 0.13),
						lay(RING, OMINOUS, 0x965ABE, 0x6E3C96).n(1.4).r(1.2, 1.55).y(0.05, 1.7).spin(0.08).climb(0.01).life(10, 14).size(0.16, 0.2),
						lay(RISE, SPELL, 0x965ABE).n(0.9).r(1.1, 1.6).y(0.2, 1).v(0.035).life(14, 22).size(0.07, 0.09)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(6, SPARK, 0x965ABE, 0xC896E6).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of(fin(5, EXPLODE, 0x5A326E).size(0.26, 0.34).r(1.1, 1.5).y(0.3, 1.6).life(12)));

		static final SketchAura DUNG = new SketchAura(
				List.of(lay(RING, GENERIC, 0x4F2A2A, 0x6E4632, 0x8C6446).n(10).r(0.4, 0.55).y(0, 0.1).spin(0.18).climb(0.088).shrink(1.04).life(20, 24).size(0.09, 0.12),
						lay(RING, GENERIC, 0x281612).n(3).r(0.4, 0.55).y(0, 0.1).spin(0.2).climb(0.088).shrink(1.04).life(20, 24).size(0.05, 0.06)),
				new Fling(0.04, 0.07, 2.2, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(8, GENERIC, 0x6E4632, 0x4F2A2A).carry(1.4).size(0.08, 0.1).life(6, 11)),
				List.of());

		static final SketchAura EMERALD = new SketchAura(
				List.of(lay(RING, GLINT, 0xFFFFFF).n(7).r(1.4, 1.6).y(0.05, 0.8).spin(0.07).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(HALO, GLITTER, 0x96F0B4, 0xDCFFE6, 0x50C878).r(1.15, 1.2).y(0.05, 0.05).every(5).count(12).spin(0.02).climb(0.085).life(22, 24).size(0.06, 0.07),
						lay(RING, SPARK, 0x78E6A0).n(1.2).r(1.2, 1.6).y(0.05, 1.7).spin(0.07).life(6, 9).size(0.07, 0.08)),
				new Fling(0.04, 0.07, 2, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0x78E6A0, 0xDCFFE6).carry(1.7).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura FLAME = new SketchAura(
				List.of(lay(RING, FIRE, 0xFFFFFF).n(8).r(1.2, 1.5).y(0.05, 0.8).spin(0.1).climb(0.068).life(18, 24).size(0.07, 0.1),
						lay(RING, GENERIC, 0xE25822, 0xFF8C32, 0xB43214).n(5).r(1.3, 1.6).y(0.05, 0.8).spin(0.1).climb(0.06).life(18, 26).size(0.08, 0.12),
						lay(RISE, LAVA, 0xFFFFFF).n(1.4).r(1, 1.6).y(0.1, 0.6).v(0.09).gravity(0.008).life(12, 18).size(0.06, 0.08)),
				new Fling(0.04, 0.07, 1.8, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(6, FIRE, 0xFFFFFF).carry(1.4).size(0.06, 0.08).life(6, 11),
						sh(5, SPARK, 0xFFA03C, 0xFFDC78).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura FOSSIL = new SketchAura(
				List.of(lay(RING, GENERIC, 0x866F12, 0xAF9641).n(6).r(1.2, 1.4).y(0.05, 0.8).spin(0.07).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, GENERIC, 0xCDB46E, 0xE1C88C).n(6).r(1.45, 1.65).y(0.05, 0.8).spin(-0.06).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, GLOW, 0xFFAA28, 0xF08C14).n(1.5).r(1.3, 1.55).y(0.05, 1.7).spin(0.04).life(12, 16).size(0.07, 0.08)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0xFFB43C, 0xCDB46E).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura FROSTBITTEN = new SketchAura(
				List.of(lay(RING, CRIT, 0x09D8EB, 0x96F5FF, 0x00A0C8).n(8).r(1, 1.3).y(0.05, 1.7).spin(0.14).climb(0.005).life(18, 26).size(0.07, 0.09),
						lay(RING, GENERIC, 0x78E6F5, 0xC8FAFF).n(4).r(1.3, 2.2).y(0.05, 0.9).spin(0.05).climb(0.005).alpha(0.45).life(18, 26).size(0.18, 0.3)),
				new Fling(0.04, 0.07, 2.4, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0x96F5FF, 0xFFFFFF).carry(1.8).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura HOLLY = new SketchAura(
				List.of(lay(RING, LEAF, 0x467850, 0x325F3C).n(5).r(1.3, 1.5).y(0.05, 0.8).spin(0.05).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, GLOW, 0xE61E28).n(1.6).r(1.32, 1.48).y(0.05, 0.8).spin(0.05).climb(0.06).life(18, 26).size(0.07, 0.08),
						lay(RAIN, GENERIC, 0xF0F8FF).n(1.2).r(0.7, 1.8).y(1.7, 1.9).v(0.035).life(24, 32).size(0.05, 0.06)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(8, SPARK, 0x50A05A, 0xE62832).carry(1.6).size(0.06, 0.09).life(6, 11),
						sh(4, LEAF, 0x467850).carry(1.4).size(0.09, 0.1).life(6, 11).gravity(0.005)),
				List.of());

		static final SketchAura JADE = new SketchAura(
				List.of(lay(RING, GLOW, 0x00A86B, 0x50D79B, 0xAAFFD2).n(6).r(1.45, 1.65).y(0.05, 0.8).spin(0.04).climb(0.06).life(18, 26).size(0.08, 0.1),
						lay(RING, GLOW, 0x4B9682, 0x5FB9A0, 0x78D2B9).n(5).r(1, 1.25).y(0.05, 0.8).spin(0.07).climb(0.065).life(14, 20).size(0.06, 0.08),
						lay(RISE, GLOW, 0x5FB9A0, 0x8CE1C8).n(1.6).r(1, 1.3).y(0.1, 1.5).v(0.015).out(0.01).life(10, 14).size(0.05, 0.06),
						lay(RING, COPPER_FIRE, 0xFFFFFF).n(0.6).r(1, 1.2).y(0.05, 0.8).spin(0.1).climb(0.065).life(14, 18).size(0.06, 0.07)),
				new Fling(0.04, 0.07, 1.8, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0x50DC96, 0x78D2B9).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura LIVID = new SketchAura(
				List.of(lay(RING, GENERIC, 0xCEB7AA, 0xE6D7CD, 0xB4A096).n(9).r(0.4, 0.55).y(0, 0.1).spin(0.17).climb(0.088).shrink(1.04).life(20, 24).size(0.09, 0.12),
						lay(RING, OMINOUS, 0xEBDCD2).n(1.8).r(0.4, 0.55).y(0, 0.1).spin(0.17).climb(0.088).shrink(1.04).life(10, 14).size(0.14, 0.17)),
				new Fling(0.04, 0.07, 2.2, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, EFFECT, 0xEBDCD2).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura MANGO = new SketchAura(
				List.of(lay(RING, GENERIC, 0xFDBE02, 0xFF961E, 0xFFDC5A).n(9).r(1.2, 1.5).y(0.05, 0.8).spin(0.09).climb(0.06).life(18, 26).size(0.08, 0.12),
						lay(RISE, GLOW, 0xFFDC64, 0xFFAA28).n(2).r(1.1, 1.6).y(0.1, 0.9).v(0.045).life(12, 18).size(0.06, 0.08)),
				new Fling(0.04, 0.07, 1.6, 0.02, 0.07, 0.92, 8, 12, 0.025),
				List.of(sh(7, SPLASH, 0xFFB41E, 0xFFD250).carry(1.4).size(0.08, 0.1).life(9, 13).gravity(0.04)),
				List.of());

		static final SketchAura MATCHA = new SketchAura(
				List.of(lay(RING, GENERIC, 0x74A12E, 0x5F8723, 0x8CB946).n(7).r(1.1, 1.3).y(0.05, 0.8).spin(0.09).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, GENERIC, 0xE1F0BE, 0xCDE4A5).n(5).r(1.45, 1.65).y(0.9, 1.7).spin(-0.07).climb(-0.06).life(18, 26).size(0.1, 0.12),
						lay(RING, GLITTER, 0xEBFAD2).n(1.5).r(1.1, 1.65).y(0.05, 1.7).spin(0.08).life(8, 12).size(0.06, 0.07)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, GLITTER, 0xA0C85A, 0xE1F0BE).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura MIDNIGHT = new SketchAura(
				List.of(lay(RING, GENERIC, 0x50216C, 0x371450, 0x6E3791).n(8).r(1.2, 1.45).y(0.05, 0.8).spin(0.07).climb(0.06).life(18, 26).size(0.09, 0.12),
						lay(RING, ENCH, 0xD7BEFF).n(1.8).r(1.55, 1.75).y(0.05, 1.7).spin(-0.05).life(10, 14).size(0.08, 0.09),
						lay(RING, GLITTER, 0xFFFFFF).n(1.8).r(1.55, 1.75).y(0.05, 1.7).spin(-0.05).life(8, 12).size(0.06, 0.07)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, GLITTER, 0xFFFFFF, 0xC8B4FF).carry(1.7).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura MOCHA = new SketchAura(
				List.of(lay(ARMS, GENERIC, 0x967969, 0x785C4E).n(5).r(1.3, 1.4).y(0, 0.08).spin(0.22).climb(0.088).count(2).jit(0.06).own(0.03).life(20, 24).size(0.09, 0.11),
						lay(ARMS, GENERIC, 0xF0E1CD, 0xE1CDB4).n(5).r(1.3, 1.4).y(0, 0.08).spin(0.22).climb(0.088).count(2).jit(0.06).own(0.03).phase(1.570796).life(20, 24).size(0.09, 0.11),
						lay(ARMS, GLITTER, 0xFFF5E1).n(1.4).r(1.3, 1.4).y(0, 0.08).spin(0.22).climb(0.088).count(2).jit(0.06).own(0.03).life(20, 24).size(0.06, 0.07)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0xF0E1CD, 0x967969).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura MYTHOLOGICAL = new SketchAura(
				List.of(lay(RING, SGA, 0xD7C846, 0xF5E682, 0xAAA528).n(7).r(1.4, 1.6).y(0.05, 0.8).spin(0.06).climb(0.06).life(18, 26).size(0.08, 0.09),
						lay(RING, GLINT, 0xFFFFFF).n(3.5).r(0.95, 1.15).y(0.05, 0.8).spin(-0.08).climb(0.065).life(18, 26).size(0.08, 0.1)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0xF0DC6E, 0x78E65A).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura NADESHIKO = new SketchAura(
				List.of(lay(RING, CHERRY, 0xFFFFFF).n(7).r(1.45, 1.7).y(0.05, 0.8).spin(0.04).climb(0.06).life(18, 26).size(0.1, 0.12),
						lay(RING, GLITTER, 0xFFF5FA).n(2.5).r(1.4, 1.7).y(0.05, 1.7).spin(0.04).climb(0.005).life(8, 12).size(0.06, 0.07)),
				new Fling(0.04, 0.07, 2, 0.02, 0.05, 0.92, 8, 12, 0),
				List.of(sh(9, CHERRY, 0xFFFFFF).carry(1.6).size(0.09, 0.11).life(6, 11).gravity(0.005)),
				List.of());

		static final SketchAura NECRON = new SketchAura(
				List.of(lay(RING, GENERIC, 0xE7413C, 0xFF6E5A, 0xBE2323).n(6).r(1.15, 1.35).y(0.05, 0.8).spin(0.11).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, GENERIC, 0xE7413C, 0xFF8C78).n(6).r(1.5, 1.7).y(0.05, 0.8).spin(-0.1).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, ENCH, 0xFF7864).n(1.8).r(1.3, 1.6).y(0.05, 1.7).spin(0.1).life(8, 12).size(0.08, 0.09),
						lay(RING, DETECT, 0xFFFFFF).n(1.2).r(1.3, 1.6).y(0.05, 1.7).spin(0.1).life(10, 10).size(0.08, 0.09)),
				new Fling(0.04, 0.07, 2, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0xFF6E5A, 0xFFC8B4).carry(1.7).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura NYANZA = new SketchAura(
				List.of(lay(RING, GLOW, 0xE9FFDB, 0xD2F5BE, 0xF5FFF0).n(7).r(1.3, 1.55).y(0.05, 0.8).spin(0.05).climb(0.06).life(18, 26).size(0.08, 0.1),
						lay(RING, GLITTER, 0xFFFFFA, 0xE6FFD7).n(3).r(1.2, 1.7).y(0.05, 1.7).spin(0.05).climb(0.01).life(8, 12).size(0.05, 0.06)),
				new Fling(0.04, 0.07, 1.6, 0.02, 0.05, 0.92, 8, 12, 0),
				List.of(sh(9, GLITTER, 0xE9FFDB, 0xFFFFFF).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura PEARLESCENT = new SketchAura(
				List.of(lay(HALO, GLITTER, 0xAAFFD7, 0x6EDCAA, 0xFFD7EB, 0xFFFAE1).r(1.3, 1.35).y(0.05, 0.05).every(3).count(14).spin(0.03).climb(0.085).life(22, 24).size(0.07, 0.08),
						lay(RING, GLOW, 0x1E7D6E, 0x115555).n(4).r(1.2, 1.5).y(0.05, 1.7).spin(0.04).climb(0.01).life(18, 26).size(0.08, 0.1)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0xAAFFD7, 0xFFE1F0).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura PELT = new SketchAura(
				List.of(lay(RING, GENERIC, 0x50414C, 0x6E5546, 0x8C6E5A, 0x5F4637).n(11).r(1.15, 1.5).y(0.05, 0.8).spin(0.09).climb(0.06).life(18, 26).size(0.1, 0.14),
						lay(RING, SWEEP, 0xD7CDCD).n(0.8).r(1.25, 1.5).y(0.3, 1.7).spin(0.09).life(8, 8).size(0.36, 0.44)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, GENERIC, 0x6E5546, 0x8C6E5A).carry(1.4).size(0.09, 0.12).life(6, 11)),
				List.of());

		static final SketchAura SECRET = new SketchAura(
				List.of(lay(RING, GENERIC, 0x7D7D7D, 0xA5A5AA, 0x5F5F64).n(8).r(1.2, 1.45).y(0.05, 0.8).spin(0.07).climb(0.06).life(18, 26).size(0.09, 0.11),
						lay(RING, GLITTER, 0xE6E8F0).n(2.5).r(1.5, 1.7).y(0.05, 1.7).spin(-0.05).life(8, 12).size(0.06, 0.07),
						lay(RING, CRIT, 0xFFFFFF).n(1.2).r(1.5, 1.7).y(0.05, 1.7).spin(-0.05).life(10, 14).size(0.07, 0.08)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0xE6E8F0, 0xFFFFFF).carry(1.7).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura TENTACLE = new SketchAura(
				List.of(lay(RING, GENERIC, 0x324D6C, 0x233755, 0x465A8C).n(9).r(1.25, 1.5).y(0.05, 0.8).spin(0.08).climb(0.06).life(18, 26).size(0.09, 0.12),
						lay(RING, GLOW, 0x96BEF0).n(1.5).r(1.25, 1.5).y(0.05, 1.7).spin(0.08).life(10, 14).size(0.07, 0.08)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0x96B4E6, 0x5A78AA).carry(1.4).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura TREASURE = new SketchAura(
				List.of(lay(RAIN, GLOW, 0xFCD12A, 0xFFEB8C).n(1.6).r(0.8, 1.8).y(1.75, 1.95).v(0.04).gravity(0.006).life(22, 30).size(0.07, 0.09),
						lay(RAIN, GOLDHEART, 0xFFFFFF).n(0.4).r(0.8, 1.6).y(1.75, 1.95).v(0.035).life(22, 30).size(0.09, 0.1),
						lay(RING, GLITTER, 0xFCD12A, 0xFFE678).n(4).r(1.3, 1.6).y(0.05, 0.8).spin(0.09).climb(0.06).life(18, 26).size(0.06, 0.07)),
				new Fling(0.04, 0.07, 1.8, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(9, SPARK, 0xFFDC5A, 0xFFF5B4).carry(1.8).size(0.06, 0.09).life(6, 11)),
				List.of(fin(4, FLASH, 0xFFD750).size(0.3, 0.36).r(1.1, 1.5).y(0.3, 1.6).life(6).alpha(0.8)));

		static final SketchAura WILD_STRAWBERRY = new SketchAura(
				List.of(lay(RING, GENERIC, 0xFF43A4, 0xEB1E5A, 0xFF78B9).n(9).r(1.25, 1.5).y(0.05, 0.8).spin(0.08).climb(0.06).life(18, 26).size(0.09, 0.12),
						lay(RING, GENERIC, 0xFFE650).n(2).r(1.25, 1.5).y(0.05, 0.8).spin(0.08).climb(0.06).life(18, 26).size(0.04, 0.05)),
				new Fling(0.04, 0.07, 1.6, 0.01, 0.04, 0.92, 8, 12, 0),
				List.of(sh(10, SPARK, 0xFF6EB9, 0xFFC8E6).carry(1.6).size(0.06, 0.09).life(6, 11)),
				List.of());

		static final SketchAura[] ALL = {BONE, BRASS, BRICK_RED, BYZANTIUM, CARMINE, CELESTE, CYCLAMEN, DARK_PURPLE, DUNG, EMERALD, FLAME, FOSSIL,
				FROSTBITTEN, HOLLY, JADE, LIVID, MANGO, MATCHA, MIDNIGHT, MOCHA, MYTHOLOGICAL, NADESHIKO, NECRON, NYANZA, PEARLESCENT, PELT, SECRET,
				TENTACLE, TREASURE, WILD_STRAWBERRY};

		static final java.util.Map<String, SketchAura> BY_DYE = java.util.Map.ofEntries(java.util.Map.entry("Bone Dye", BONE),
				java.util.Map.entry("Brass Dye", BRASS), java.util.Map.entry("Brick Red Dye", BRICK_RED), java.util.Map.entry("Byzantium Dye", BYZANTIUM),
				java.util.Map.entry("Carmine Dye", CARMINE), java.util.Map.entry("Celeste Dye", CELESTE), java.util.Map.entry("Cyclamen Dye", CYCLAMEN),
				java.util.Map.entry("Dark Purple Dye", DARK_PURPLE), java.util.Map.entry("Dung Dye", DUNG), java.util.Map.entry("Emerald Dye", EMERALD),
				java.util.Map.entry("Flame Dye", FLAME), java.util.Map.entry("Fossil Dye", FOSSIL), java.util.Map.entry("Frostbitten Dye", FROSTBITTEN),
				java.util.Map.entry("Holly Dye", HOLLY), java.util.Map.entry("Jade Dye", JADE), java.util.Map.entry("Livid Dye", LIVID),
				java.util.Map.entry("Mango Dye", MANGO), java.util.Map.entry("Matcha Dye", MATCHA), java.util.Map.entry("Midnight Dye", MIDNIGHT),
				java.util.Map.entry("Mocha Dye", MOCHA), java.util.Map.entry("Mythological Dye", MYTHOLOGICAL), java.util.Map.entry("Nadeshiko Dye", NADESHIKO),
				java.util.Map.entry("Necron Dye", NECRON), java.util.Map.entry("Nyanza Dye", NYANZA), java.util.Map.entry("Pearlescent Dye", PEARLESCENT),
				java.util.Map.entry("Pelt Dye", PELT), java.util.Map.entry("Secret Dye", SECRET), java.util.Map.entry("Tentacle Dye", TENTACLE),
				java.util.Map.entry("Treasure Dye", TREASURE), java.util.Map.entry("Wild Strawberry Dye", WILD_STRAWBERRY));
	}

	abstract static class DyeFx {
		static final int BURST_AT = 33, LAST_TICK = 50;

		final RingFx fx = new RingFx();
		final double intensity;
		int tick = -1;

		DyeFx(double intensity) {
			this.intensity = intensity;
		}

		final void start() {
			stop();
			tick = 0;
			Minecraft client = Minecraft.getInstance();
			if (Auras.target() != null) prepare(client, Auras.target().position());
			step();
		}

		final void tick() {
			if (tick < 0) return;
			tick++;
			if (tick > LAST_TICK) {
				stop();
				return;
			}
			step();
		}

		final void stop() {
			fx.clear();
			tick = -1;
			reset();
		}

		void prepare(Minecraft client, Vec3 at) {}

		void reset() {}

		abstract void spawn(Minecraft client, Vec3 center, double e);

		abstract void fling(Vec3 center);

		abstract void shed(Minecraft client);

		private void step() {
			Minecraft client = Minecraft.getInstance();
			net.minecraft.world.entity.Entity player = Auras.target();
			if (player == null || client.level == null) {
				stop();
				return;
			}
			Vec3 center = Auras.center(player);
			double floor = center.y + 0.1;
			spawn(client, center, totemCurve(tick));
			fx.windUp(tick);
			if (tick == BURST_AT) fling(center);
			if (tick >= BURST_AT && tick < BURST_AT + SHED_TICKS) shed(client);
			fx.update(center, floor);
		}

		int n(double x) {
			return RingFx.n(x, intensity);
		}

		static int pick(int[] colors) {
			return colors[RANDOM.nextInt(colors.length)];
		}

		Bit swirl(Particle p, int life, double a, double r, double h, double spin, double climb) {
			if (p == null) return null;
			Bit b = fx.ride(p, Mode.SWIRL, life, a, r, h);
			b.spin = spin;
			b.climb = climb;
			return b;
		}

		static Particle dust(Minecraft client, Vec3 at, double size, int life, int color) {
			return make(client, new DustParticleOptions(color, 1f), at, size, life, color);
		}

		static TextureAtlasSprite modSprite(Minecraft client, String name) {
			try {
				var atlas = client.getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.PARTICLES);
				TextureAtlasSprite s = atlas.getSprite(net.minecraft.resources.Identifier.fromNamespaceAndPath("dyeluxe", name));
				return s == atlas.missingSprite() ? null : s;
			} catch (RuntimeException e) {
				return null;
			}
		}

		static double lookAngle(Minecraft client) {
			Vec3 look = Auras.target() == null ? new Vec3(1, 0, 0) : Auras.target().getLookAngle();
			return Math.atan2(look.z, look.x);
		}

		static TextureAtlasSprite sprite(Minecraft client, ParticleOptions type, Vec3 at) {
			return spriteOf(client, type, at);
		}
	}

	static final class RingFx {
		static final double RADIUS = 1.6, HEIGHT = 0.9;

		enum Mode {
			SWIRL,
			FREE
		}

		static final class Bit {
			final Particle particle;
			Mode mode;
			int life, age;
			double a, r, h, spin;
			double climb, shrink = 1;
			double x, y, z, vx, vy, vz, friction = 1, gravity;
			boolean flung, tilted;
			double tilt, yaw;
			double tang;
			float alpha = -1;

			Bit(Particle particle, Mode mode, int life) {
				this.particle = particle;
				this.mode = mode;
				this.life = life;
			}
		}

		private final List<Bit> bits = new ArrayList<>();

		static Vec3 ringPoint(Vec3 center, double a, double r, double h) {
			return new Vec3(center.x + Math.cos(a) * r, center.y + h, center.z + Math.sin(a) * r);
		}

		static Vec3 tiltPoint(Vec3 center, double a, double r, double h, double tilt, double yaw) {
			double x = Math.cos(a) * r, s = Math.sin(a) * r, py = s * Math.sin(tilt), pz = s * Math.cos(tilt);
			return new Vec3(center.x + x * Math.cos(yaw) - pz * Math.sin(yaw), center.y + h + py, center.z + x * Math.sin(yaw) + pz * Math.cos(yaw));
		}

		static Particle make(Minecraft client, ParticleOptions type, Vec3 at, double size, int life, int rgb) {
			Particle p = create(client, type, at.x, at.y, at.z, 0, 0, 0);
			if (p == null) return null;
			p.setParticleSpeed(0, 0, 0);
			p.setLifetime(life + 2);
			if (p instanceof SingleQuadParticle quad) {
				setQuadSize(quad, (float) size);
				quad.setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
			}
			if (p instanceof SimpleAnimatedParticle animated) animated.setFadeColor(rgb);
			return p;
		}

		Bit ride(Particle p, Mode mode, int life, double a, double r, double h) {
			Bit b = new Bit(p, mode, life);
			b.a = a; b.r = r; b.h = h;
			bits.add(b);
			return b;
		}

		Bit free(Particle p, int life, Vec3 at, double vx, double vy, double vz, double friction) {
			Bit b = new Bit(p, Mode.FREE, life);
			b.x = at.x; b.y = at.y; b.z = at.z;
			b.vx = vx; b.vy = vy; b.vz = vz; b.friction = friction;
			bits.add(b);
			return b;
		}

		static void release(Bit b, Vec3 center, double vx, double vy, double vz, double friction) {
			if (b.mode != Mode.FREE) {
				Vec3 at = b.tilted ? tiltPoint(center, b.a, b.r, b.h, b.tilt, b.yaw) : ringPoint(center, b.a, b.r, b.h);
				b.x = at.x; b.y = at.y; b.z = at.z;
				b.mode = Mode.FREE;
			}
			b.vx = vx; b.vy = vy; b.vz = vz; b.friction = friction;
		}

		static final class HeldParticle extends SingleQuadParticle {
			HeldParticle(net.minecraft.client.multiplayer.ClientLevel level, Vec3 at, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite) {
				super(level, at.x, at.y, at.z, sprite);
				this.gravity = 0;
				this.hasPhysics = false;
			}

			@Override
			protected Layer getLayer() {
				return Layer.TRANSLUCENT;
			}
		}

		static net.minecraft.client.renderer.texture.TextureAtlasSprite spriteOf(Minecraft client, ParticleOptions type, Vec3 at) {
			Particle p = create(client, type, at.x, at.y, at.z, 0, 0, 0);
			if (p == null) return null;
			p.remove();
			try {
				if (SPRITE != null && p instanceof SingleQuadParticle quad) return (net.minecraft.client.renderer.texture.TextureAtlasSprite) SPRITE.get(quad);
			} catch (ReflectiveOperationException | RuntimeException ignored) {
			}
			return null;
		}

		static Particle makeHeld(Minecraft client, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, Vec3 at, double size, int life, int rgb) {
			if (sprite == null || client.level == null) return null;
			HeldParticle p = new HeldParticle(client.level, at, sprite);
			Auras.add(client, p);
			p.setParticleSpeed(0, 0, 0);
			p.setLifetime(life + 2);
			setQuadSize(p, (float) size);
			p.setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
			return p;
		}

		static final int SHED_TICKS = 5;
		private double spinBoost = 1;

		void windUp(int tick) {
			spinBoost = 1 + Math.max(0, tick - 25) * 0.09;
		}

		void fling(Vec3 center, double outMin, double outMax, double tang, double upMin, double upMax, double friction,
				int lifeMin, int lifeMax, double gravity) {
			for (Bit b : bits) {
				if (b.mode == Mode.FREE) continue;
				double cos = Math.cos(b.a), sin = Math.sin(b.a), out = between(outMin, outMax);
				double along = (b.tang != 0 ? b.tang : tang) * b.spin * b.r;
				release(b, center, cos * out - sin * along, between(upMin, upMax), sin * out + cos * along, friction);
				b.flung = true;
				b.gravity = gravity;
				b.life = Math.min(b.life, b.age + (int) between(lifeMin, lifeMax));
			}
		}

		interface Shed {
			void at(Vec3 at, double vx, double vy, double vz);
		}

		void shed(int count, double carry, Shed make) {
			List<Bit> flung = bits.stream().filter(b -> b.flung).toList();
			if (flung.isEmpty()) return;
			for (int i = 0; i < count; i++) {
				Bit b = flung.get(RANDOM.nextInt(flung.size()));
				make.at(new Vec3(b.x, b.y, b.z), b.vx * carry, between(0.03, 0.1), b.vz * carry);
			}
		}

		void update(Vec3 center, double floor) {
			for (Iterator<Bit> it = bits.iterator(); it.hasNext(); ) {
				Bit b = it.next();
				if (!b.particle.isAlive()) {
					it.remove();
					continue;
				}
				double x, y, z;
				switch (b.mode) {
					case SWIRL -> {
						b.a += b.spin * spinBoost;
						b.h += b.climb;
						b.r *= b.shrink;
					}
					case FREE -> {
						b.vy -= b.gravity;
						b.x += b.vx; b.y += b.vy; b.z += b.vz;
						b.vx *= b.friction; b.vy *= b.friction; b.vz *= b.friction;
					}
				}
				if (b.mode == Mode.FREE) {
					x = b.x; y = b.y; z = b.z;
				} else {
					Vec3 at = b.tilted ? tiltPoint(center, b.a, b.r, b.h, b.tilt, b.yaw) : ringPoint(center, b.a, b.r, b.h);
					x = at.x; y = at.y; z = at.z;
				}
				if (b.particle instanceof SketchAura.SketchParticle sp) sp.frame(b.age, b.life);
				b.particle.setPos(x, Math.max(floor, y), z);
				if (b.alpha >= 0 && b.particle instanceof SingleQuadParticle quad) {
					double k = (b.age + 1) / (double) b.life;
					setAlpha(quad, (float) (b.alpha * Math.min(1, Math.max(0, (1 - k) / 0.3))));
				}
				if (++b.age >= b.life) {
					b.particle.remove();
					it.remove();
				}
			}
		}

		void clear() {
			for (Bit b : bits) b.particle.remove();
			bits.clear();
			spinBoost = 1;
		}

		private static final Field QUAD_SIZE = field("quadSize"), ALPHA = field("alpha"), SPRITE = field("sprite");

		private static Field field(String name) {
			try {
				Field f = SingleQuadParticle.class.getDeclaredField(name);
				f.setAccessible(true);
				return f;
			} catch (ReflectiveOperationException | RuntimeException e) {
				return null;
			}
		}

		static void setQuadSize(SingleQuadParticle p, float size) {
			try {
				if (QUAD_SIZE != null) {
					QUAD_SIZE.setFloat(p, size);
					return;
				}
			} catch (ReflectiveOperationException | RuntimeException ignored) {
			}
			p.scale(size / 0.1f);
		}

		static void setAlpha(SingleQuadParticle p, float alpha) {
			try {
				if (ALPHA != null) ALPHA.setFloat(p, alpha);
			} catch (ReflectiveOperationException | RuntimeException ignored) {
			}
		}

		static int n(double x, double intensity) {
			return count(x * intensity);
		}

		static int until(int t, double life) {
			return Math.max(4, Math.min((int) life, 44 - t));
		}

		static double angle() {
			return RANDOM.nextDouble() * Math.PI * 2;
		}
	}

	static final class ParticleFx {
		static final RandomSource RANDOM = RandomSource.create();
		static final int TOTEM_TICKS = 40;

		private ParticleFx() {}

		static double totemCurve(int t) {
			if (t < 0 || t >= TOTEM_TICKS) return 0;
			double f = t / (double) TOTEM_TICKS, f1 = f * f, f2 = f * f1;
			double f3 = 10.25 * f2 * f1 - 24.95 * f1 * f1 + 25.5 * f2 - 13.8 * f1 + 4 * f;
			return Math.max(0, Math.sin(f3 * Math.PI));
		}

		static Particle create(Minecraft client, ParticleOptions type, double x, double y, double z, double vx, double vy, double vz) {
			return Auras.create(client, type, x, y, z, vx, vy, vz);
		}

		static Vec3 unit() {
			double z = RANDOM.nextDouble() * 2 - 1, a = RANDOM.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - z * z);
			return new Vec3(s * Math.cos(a), z, s * Math.sin(a));
		}

		static double between(double a, double b) {
			return a + RANDOM.nextDouble() * (b - a);
		}

		static int count(double x) {
			return (int) x + (RANDOM.nextDouble() < x % 1 ? 1 : 0);
		}
	}
}
