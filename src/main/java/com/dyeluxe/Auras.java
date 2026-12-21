package com.dyeluxe;

import static com.dyeluxe.Auras.ParticleFx.*;
import static com.dyeluxe.Auras.RingFx.*;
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
			default -> null;
		};
	}

	static void tick() {
		if (other != null && System.nanoTime() > runningUntil) other = null;
		try {
			for (DyeFx fx : VEILS) fx.tick();
			IcebergAura.tick();
			AquamarineAura.tick();
			PeriwinkleAura.tick();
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
			Vec3 center = player.position();
			double floor = player.getY() + 0.1;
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
			Vec3 center = player.position();
			double floor = player.getY() + 0.1;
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
			Vec3 center = player.position();
			double floor = player.getY() + 0.1;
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
			Vec3 center = player.position();
			double floor = player.getY() + 0.1;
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
			boolean flung;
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
				Vec3 at = ringPoint(center, b.a, b.r, b.h);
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
			client.particleEngine.add(p);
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
					Vec3 at = ringPoint(center, b.a, b.r, b.h);
					x = at.x; y = at.y; z = at.z;
				}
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
			return client.particleEngine.createParticle(type, x, y, z, vx, vy, vz);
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
