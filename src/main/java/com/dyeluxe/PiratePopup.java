package com.dyeluxe;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public final class PiratePopup {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");
	private static final ExecutorService POOL = Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors() / 2), r -> {
		Thread t = new Thread(r, "Dyeluxe popup");
		t.setDaemon(true);
		t.setPriority(Thread.MIN_PRIORITY);
		return t;
	});
	private static final ExecutorService HEAD_WORKER = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "Dyeluxe popup heads");
		t.setDaemon(true);
		t.setPriority(Thread.MIN_PRIORITY);
		return t;
	});

	private static final double F = 1 / 60.0, TOTAL = 10;
	private static final double[] FLY_Y = {317, 298, 269.5, 233, 205, 178.5, 155, 133, 113.5, 96, 80.5, 66.5, 54, 43.5, 34, 26, 19.5, 13.5, 9, 5.5, 3, 1, 0};
	private static final double[] FLY_S = {.37, .548, .67, .751, .782, .812, .838, .863, .883, .898, .919, .929, .939, .949, .959, .975, .98, .98, .99, .99, 1, 1, 1};
	private static final double[] STREAK = {145, 221, 273, 309, 334, 349, 353, 370, 370, 371};
	private static final double[] RING_O = {0, 60, 75, 110, 150, 190, 240, 300, 405, 452, 491, 530, 567, 597, 624, 637, 660, 685, 700, 718, 740, 757, 773, 790, 805, 818, 830};
	private static final double[] RING_I = {0, 0, 0, 40, 100, 150, 190, 215, 230, 328, 390, 440, 481, 515, 551, 571, 598, 620, 644, 667, 690, 707, 723, 740, 755, 768, 780};
	private static final double[] RING_A = {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .8, .75, .55, .5, .45, .35, .2, .1, 0};
	private static final double[] TOKEN = {0, .43, 1.09, 1.5, 1.5, 1.4, 1.3, 1.2, 1.12, 1.05, 1.01, 1};
	private static final double[] SETTLE = {0, .13, .39, .61, .77, .87, .93, .97, .99, 1};
	private static final double[] GHOST_IN = {0, .2, .45, .62, .78, .9, .95, 1};
	private static final double[] GHOST_OUT = {1, .94, .88, .8, .73, .64, .56, .43, .31, .22, .11, .06, .04, .02, 0};
	private static final double[] JIT = {0.06, 2.4, 2.14, 2.92, 3.18, 2.14, -0.46, -1.76, -2.28, -1.76, 1.1, 2.66, 1.1, -1.76, -2.54, -3.06, -2.02, 0.06, 2.14, 0.58, -0.46, 0.58, 0.32, -2.02, -0.46, 1.62, -0.46, -3.06, -2.02, 0.58, 0.58, -2.54, -3.83, -1.76, 1.62, 3.44, 5, 2.92, 1.36, 1.1, 1.88, 2.14, 1.62, 0.06, -1.24, -2.28, -0.72, 0.32, 0.06, -0.2, 0.84, 2.14, 0.58, -2.28, -3.57};

	private static final double[][] CARD_IN = {{-64, -64}, {64, -43}, {69, 52}, {-65, 58}};
	private static final double[][] CARD_OUT = {{-98, -92}, {96, -74}, {85, 70}, {-89, 90}};
	private static final int CARD_FRAMES = 10;
	private static final double CARD_STEP = 1 / 20.0;
	private static final int RING_KEEP = 13;
	private static final double RAY_W = .13, RAY_L = 550;
	private static volatile int headTex = 206;
	private static final double HEAD_FILL = 0.8935;
	private static final int HEADS_ON_GPU = 3;
	private static final double SIDE_X0 = 18 - .38 * -10, SIDE_LEN = 380, MID_L = 464;

	private static final int[] WHITE = {255, 255, 255}, BLACK = {0, 0, 0};
	private static final int[] CR = {255, 0, 0}, CW = {0, 255, 0};
	private static volatile double SCREEN = 1;

	private record Tex(Identifier id, int w, int h, float ox, float oy, float sx, float sy) {}

	private record Part(Tex tint, Tex white) {}

	private record Img(BufferedImage bi, float ox, float oy, float sx, float sy, boolean mips) {}

	private record Layers(NativeImage[] tint, NativeImage[] white, float ox, float oy, float sx, float sy) {}

	private static final class Shared {
		final Part[] cards = new Part[CARD_FRAMES];
		final Part[] rings = new Part[RING_KEEP];
		Part shadow, wing, block, sideStreak, midStreak, ray, titleGlow, tri, band;
		Part cardSmall, wingSmall, blockSmall, sideStreakSmall;
	}

	private static final double SMALL = 1 - .347;

	private record HeadTex(Tex full, Tex small, Tex big) {}

	private static int headSmall() {
		return 2 * (int) Math.round(headTex * SMALL / 2);
	}

	private record Shard(double ang, double rmax, double rot, double vr, double size, double tint, double life) {}

	private static final List<Shard> SHARDS = new ArrayList<>();

	static {
		long[] s = {11};
		java.util.function.DoubleSupplier r = () -> (s[0] = (s[0] * 16807) % 2147483647) / 2147483647.0;
		for (int i = 0; i < 80; i++) {
			double ang = r.getAsDouble() * Math.PI * 2, rmax = 120 + r.getAsDouble() * 560, rot = r.getAsDouble() * 6;
			double vr = (r.getAsDouble() - .5) * 8, size = 12 + r.getAsDouble() * 12, tint = r.getAsDouble() * .8;
			double life = .3 + r.getAsDouble() * .75;
			life += r.getAsDouble() < .2 ? .4 : 0;
			SHARDS.add(new Shard(ang, rmax, rot, vr, size, tint, life));
		}
	}

	private static volatile Shared shared;
	private static volatile boolean sharedStarted;
	private static final Map<String, byte[][]> HEAD_PNG = new ConcurrentHashMap<>();
	private static final Set<String> HEAD_PNG_PENDING = ConcurrentHashMap.newKeySet();
	private static final LinkedHashMap<String, HeadTex> HEADS = new LinkedHashMap<>(8, .75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, HeadTex> e) {
			if (size() <= HEADS_ON_GPU) return false;
			Minecraft.getInstance().getTextureManager().release(e.getValue().full().id());
			Minecraft.getInstance().getTextureManager().release(e.getValue().small().id());
			Minecraft.getInstance().getTextureManager().release(e.getValue().big().id());
			return true;
		}
	};
	private static final Set<String> HEADS_LOADING = ConcurrentHashMap.newKeySet();
	private static final Set<String> HEADS_FAILED = ConcurrentHashMap.newKeySet();

	private static volatile String dye;
	private static volatile int dyeHex;
	private static volatile boolean waiting;
	private static volatile long start;
	private static volatile boolean playing;
	private static volatile boolean withJingle;
	private static volatile boolean auraPending;
	private static final double POP_T = 1.15;
	private static final double REVEAL_T = 2.0;
	private static final java.util.ArrayDeque<Component> HELD = new java.util.ArrayDeque<>();
	private static long heldAt;
	private static final long HOLD_MAX_NANOS = 6_000_000_000L;

	private PiratePopup() {}

	public static void init() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("dyeluxe", "pirate_popup"), PiratePopup::render);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (DyeluxeSettings.animation() == DyeluxeSettings.Animation.PIRATE) preload();
		}));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			HELD.clear();
			PRE.clear();
			pendingBlank = null;
			expect = EXPECT_NONE;
			playing = false;
			waiting = false;
			auraPending = false;
			HEADS_FAILED.clear();
			lastShownBlank = false;
		}));
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (pendingBlank != null && System.nanoTime() - pendingAt > BLANK_WAIT && client.player != null) flushBlank();
			releaseHeld(false);
			if (!PRE.isEmpty() && System.nanoTime() - diceAt > DICE_WAIT && client.player != null) releaseDice();
			if (!playing) return;
			if (shotPending && time() >= (dice == TotemDice.Mode.DELETED ? BREAK - .06 : SHOT_T)) {
				shotPending = false;
				AutoScreenshot.take(dye);
			}
			if (auraPending && client.player != null && time() >= POP_T) {
				auraPending = false;
				String d = dye;
				if (d != null) Auras.start(d);
			}
		});
	}

	private static void releaseHeld(boolean frame) {
		if (HELD.isEmpty() || Minecraft.getInstance().player == null) return;
		boolean found = playing && start >= heldAt && time() >= REVEAL_T;
		if (!found && (frame || System.nanoTime() - heldAt < HOLD_MAX_NANOS)) return;
		if (addLead && !lastShownBlank) put(Component.literal(""));
		while (!HELD.isEmpty()) {
			Component line = HELD.poll();
			put(line);
			noteShown(DyeluxeText.plain(line));
		}
		expect = EXPECT_NONE;
	}

	private static final int EXPECT_NONE = 0, EXPECT_ODDS = 1, EXPECT_VINCENT = 2, EXPECT_BLANK = 3;
	private static int expect = EXPECT_NONE;
	private static long lastHeldAt;
	private static boolean addLead;
	private static boolean lastShownBlank;
	private static final java.util.regex.Pattern ODDS = java.util.regex.Pattern.compile(
			"An? [A-Za-z ]+ [\\d.,]+[kKmMbB]?/[\\d.,]+[kKmMbB]? \\([<>~]?[\\d.,]+%\\) chance!.*");
	private static final String VINCENT = "Talk to Vincent in the Artist";

	private static boolean inWindow() {
		return !HELD.isEmpty() && System.nanoTime() - lastHeldAt <= 1_000_000_000L;
	}

	static boolean holdBlank(Component message) {
		if (expect == EXPECT_NONE || !inWindow()) return false;
		HELD.add(message);
		expect = EXPECT_NONE;
		lastHeldAt = System.nanoTime();
		return true;
	}

	static boolean holdFollower(Component message, String first) {
		if (expect == EXPECT_NONE || !inWindow()) return false;
		if (expect == EXPECT_ODDS && ODDS.matcher(first).matches()) {
			expect = EXPECT_VINCENT;
		} else if ((expect == EXPECT_ODDS || expect == EXPECT_VINCENT) && (first.startsWith("Tragically, this item was DELETED")
				|| first.startsWith("Miraculously, this item was DOUBLED"))) {
			expect = EXPECT_VINCENT;
		} else if ((expect == EXPECT_ODDS || expect == EXPECT_VINCENT) && first.startsWith(VINCENT)) {
			expect = EXPECT_BLANK;
		} else {
			return false;
		}
		HELD.add(message);
		lastHeldAt = System.nanoTime();
		return true;
	}

	private static Component pendingBlank;
	private static long pendingAt;
	private static boolean pendingTest;
	private static final long BLANK_WAIT = 100_000_000L;

	static void pendBlank(Component message) {
		flushBlank();
		pendingBlank = message;
		pendingAt = System.nanoTime();
		pendingTest = DyeluxeText.testing;
	}

	static void flushBlank() {
		Component line = pendingBlank;
		if (line == null) return;
		pendingBlank = null;
		if (pendingTest) DyeluxeText.sendQuiet(line);
		else DyeluxeText.send(line);
		noteShown("");
	}

	static void otherDrop() {
		expect = EXPECT_NONE;
	}

	private static boolean heldTest;

	private static void put(Component line) {
		if (heldTest) DyeluxeText.sendQuiet(line);
		else DyeluxeText.send(line);
	}

	static void noteShown(String plain) {
		lastShownBlank = plain.isBlank() || plain.endsWith("\n");
	}

	static void holdMessage(Component message, String plain) {
		heldTest = DyeluxeText.testing;
		pendingBlank = null;
		if (!PRE.isEmpty() && System.nanoTime() - diceAt <= DICE_WAIT) HELD.addAll(PRE);
		PRE.clear();
		HELD.add(message);
		heldAt = lastHeldAt = System.nanoTime();
		expect = plain.contains(VINCENT) ? EXPECT_NONE : EXPECT_ODDS;
		addLead = !plain.startsWith("\n");
	}

	private static final List<Component> PRE = new ArrayList<>();
	private static long diceAt;
	private static boolean diceTest;
	private static final long DICE_WAIT = 1_000_000_000L;

	static void holdDice(Component message) {
		if (inWindow()) {
			HELD.add(message);
			lastHeldAt = System.nanoTime();
			return;
		}
		if (!PRE.isEmpty() && System.nanoTime() - diceAt > DICE_WAIT) releaseDice();
		PRE.add(message);
		diceAt = System.nanoTime();
		diceTest = DyeluxeText.testing;
	}

	private static void releaseDice() {
		while (!PRE.isEmpty()) {
			Component line = PRE.remove(0);
			if (diceTest) DyeluxeText.sendQuiet(line);
			else DyeluxeText.send(line);
			noteShown(DyeluxeText.plain(line));
		}
	}

	static void releaseNow() {
		while (!HELD.isEmpty()) put(HELD.poll());
		expect = EXPECT_NONE;
	}

	static void preload() {
		ensureShared();
		for (String n : DyeluxeScreen.listedNames()) preloadHead(n);
	}

	static void play(String dyeName, int hex, boolean jingle, boolean aura) {
		play(dyeName, hex, jingle, aura, TotemDice.Mode.NONE);
	}

	static boolean nextLootshared;
	private static boolean lootshared;

	static void play(String dyeName, int hex, boolean jingle, boolean aura, TotemDice.Mode diceMode) {
		lootshared = nextLootshared;
		nextLootshared = false;
		dice = diceMode;
		broke = false;
		bits = null;
		if (diceMode == TotemDice.Mode.DELETED) loadFace(dyeName);
		dye = dyeName;
		dyeHex = hex;
		withJingle = jingle;
		auraPending = aura;
		playing = false;
		waiting = true;
		ensureShared();
		loadHead(dyeName);
		DyeHeads.skinTexture(dyeName, id -> {});
		tryStart();
	}

	private static void tryStart() {
		String d = dye;
		if (!waiting || shared == null || d == null) return;
		if (!HEADS.containsKey(d) && !HEADS_FAILED.contains(d)) return;
		waiting = false;
		start = System.nanoTime();
		playing = true;
		shotPending = true;
		if (withJingle) DyeJingle.play();
	}

	private static boolean shotPending;
	private static final double SHOT_T = 3.6;

	private static double time() {
		return (System.nanoTime() - start) / 1e9;
	}

	private static TotemDice.Mode dice = TotemDice.Mode.NONE;
	private static final double BREAK = 1.75, BREAK_LIFE = BlockBreak.LIFE;
	private static boolean broke;
	private static java.util.List<BlockBreak.Bit> bits;
	private static volatile int[] face;
	private static String faceDye;

	private static void loadFace(String dyeName) {
		if (dyeName.equals(faceDye) && face != null) return;
		faceDye = dyeName;
		face = null;
		DyeHeads.facesAsync(dyeName, px -> {
			if (dyeName.equals(faceDye)) face = px;
		});
	}

	static boolean late(String dyeName, boolean doubled) {
		if (dice != TotemDice.Mode.NONE || !dyeName.equals(dye) || !(waiting || playing && time() < 1.0)) return false;
		dice = doubled ? TotemDice.Mode.DOUBLED : TotemDice.Mode.DELETED;
		if (!doubled) loadFace(dyeName);
		return true;
	}

	private static void shatter(GuiGraphicsExtractor g, int[] c, double tt, double ay) {
		if (bits == null) {
			java.util.List<BlockBreak.Bit> made = new java.util.ArrayList<>();
			java.util.Random r = new java.util.Random();
			float card = 180, cardH = 170, head = (float) (184 / Math.sqrt(2));
			for (int side = -1; side <= 1; side += 2) {
				float x = side * 140, y = (float) ay;
				BlockBreak.burst(made, x - card / 2, y - cardH / 2, card, cardH, card, true, r);
				BlockBreak.burst(made, x - head / 2, y - head / 2, head, head, head, false, r);
			}
			bits = made;
		}
		BlockBreak.draw(g, bits, tt * 20, face, rgb(c), rgb(c));
	}
	private static double suffixHalf() {
		return Minecraft.getInstance().font.width(Component.literal(" x2").withStyle(ChatFormatting.BOLD)) * 7.0 / 2;
	}

	private static final double[] KICKS = {.65, .8, .95};
	private static final double TEXT_SHIFT = 1.85 - 1.72, WING_SHIFT = 2.15 - 1.83, GHOST_SHIFT = 2.4 - 1.88;

	private static double cardTime(double r) {
		if (r <= 1.2) return r * (1.566 / 1.2);
		if (r <= 4.2) return 1.566 + (r - 1.2) * ((5.1 - 1.566) / 3.0);
		return 5.1 + (r - 4.2);
	}

	private static double beat(double t, double[] beats, double len) {
		double v = 0;
		for (double b : beats) {
			double d = t - b;
			if (d >= 0 && d < len) v = Math.max(v, Math.pow(1 - d / len, 2));
		}
		return v;
	}

	private static double kick(double t) {
		double v = 0;
		for (int i = 0; i < KICKS.length; i++) {
			double d = t - KICKS[i];
			if (d >= 0 && d < .14) v += (i % 2 == 0 ? 6 : -6) * Math.pow(1 - d / .14, 2);
		}
		return v;
	}

	private static final class PopupTexture extends AbstractTexture {
		PopupTexture(String label, NativeImage[] levels) {
			var device = RenderSystem.getDevice();
			NativeImage top = levels[0];
			this.texture = device.createTexture(label, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM,
					top.getWidth(), top.getHeight(), 1, levels.length);
			this.textureView = device.createTextureView(this.texture);
			this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, levels.length > 1);
			var encoder = device.createCommandEncoder();
			for (int i = 0; i < levels.length; i++) {
				encoder.writeToTexture(this.texture, levels[i], i, 0, 0, 0);
				levels[i].close();
			}
		}
	}

	private static long gpuBytes;

	private static Tex register(String name, NativeImage[] levels, float ox, float oy, float sx, float sy) {
		if (levels == null) return null;
		int w = levels[0].getWidth(), h = levels[0].getHeight();
		for (NativeImage l : levels) gpuBytes += 4L * l.getWidth() * l.getHeight();
		Identifier id = Identifier.fromNamespaceAndPath("dyeluxe", "popup/" + name);
		Minecraft.getInstance().getTextureManager().register(id, new PopupTexture("Dyeluxe popup " + name, levels));
		return new Tex(id, w, h, ox, oy, sx, sy);
	}

	private static void ensureShared() {
		if (sharedStarted) return;
		sharedStarted = true;
		Minecraft mc = Minecraft.getInstance();
		SCREEN = Math.max(.5, mc.getWindow().getHeight() / 1080.0);
		headTex = 2 * (int) Math.round(184 / HEAD_FILL * SCREEN / 2);
		CompletableFuture.runAsync(() -> {
			try {
				long t0 = System.nanoTime();
				List<String> names = new ArrayList<>();
				List<Supplier<Img>> jobs = new ArrayList<>();
				for (int j = 0; j < CARD_FRAMES; j++) {
					double t = 1.1 + j * CARD_STEP;
					double charge = charge(t), bulge = .09 * easeInOut(seg(t, 1.22, 1.45)), white = .5 * seg(t, 1.49, 1.55);
					double r = SCREEN * (1 + .25 * charge);
					names.add("card_" + j);
					jobs.add(() -> cardJob(() -> big(card(charge, bulge, white, r * 4))));
				}
				for (int j = 0; j < RING_KEEP; j++) {
					int i = 1 + 2 * j;
					names.add("ring_" + i);
					jobs.add(() -> ring(i));
				}
				names.addAll(List.of("shadow", "wing", "block", "side_streak", "mid_streak", "ray", "title_glow", "confetti", "band",
						"card_small", "wing_small", "block_small", "side_streak_small"));
				jobs.addAll(List.of(PiratePopup::shadow, () -> big(wing(2, 2)), () -> big(block(2, 2)), () -> big(sideStreak(2, 2)),
						() -> shrink(midStreak()), PiratePopup::ray, PiratePopup::titleGlow, PiratePopup::triangle, PiratePopup::band,
						() -> shrink(card(0, 0, 0, SCREEN * SMALL * SS)), () -> shrink(wing(SMALL, SS)), () -> shrink(block(SMALL, SS)),
						() -> shrink(sideStreak(SMALL, SS))));
				List<CompletableFuture<Layers>> futures = new ArrayList<>();
				for (Supplier<Img> job : jobs) futures.add(CompletableFuture.supplyAsync(() -> prepare(job.get()), POOL));
				List<Layers> done = new ArrayList<>();
				for (CompletableFuture<Layers> f : futures) done.add(f.join());
				long ms = (System.nanoTime() - t0) / 1_000_000;
				mc.execute(() -> { try {
					Shared s = new Shared();
					List<Part> parts = new ArrayList<>();
					for (int k = 0; k < done.size(); k++) parts.add(upload(names.get(k), done.get(k)));
					int k = 0;
					for (int j = 0; j < CARD_FRAMES; j++) s.cards[j] = parts.get(k++);
					for (int j = 0; j < RING_KEEP; j++) s.rings[j] = parts.get(k++);
					s.shadow = parts.get(k++);
					s.wing = parts.get(k++);
					s.block = parts.get(k++);
					s.sideStreak = parts.get(k++);
					s.midStreak = parts.get(k++);
					s.ray = parts.get(k++);
					s.titleGlow = parts.get(k++);
					s.tri = parts.get(k++);
					s.band = parts.get(k++);
					s.cardSmall = parts.get(k++);
					s.wingSmall = parts.get(k++);
					s.blockSmall = parts.get(k++);
					s.sideStreakSmall = parts.get(k++);
					shared = s;
					LOGGER.info("[Dyeluxe] Drop popup ready ({} ms, {} MB on the graphics card, drawn 1:1 for your screen, made once for every dye)",
							ms, String.format(Locale.ROOT, "%.1f", gpuBytes / 1048576.0));
					tryStart();
				} catch (Throwable e) {
					LOGGER.error("[Dyeluxe] Could not upload the drop popup", e);
					sharedStarted = false;
				} });
			} catch (Throwable e) {
				LOGGER.error("[Dyeluxe] Could not make the drop popup", e);
				sharedStarted = false;
			}
		}, r -> {
			Thread th = new Thread(r, "Dyeluxe popup setup");
			th.setDaemon(true);
			th.start();
		});
	}

	private static Part upload(String name, Layers l) {
		if (l == null) return null;
		return new Part(register(name, l.tint, l.ox, l.oy, l.sx, l.sy), register(name + "_w", l.white, l.ox, l.oy, l.sx, l.sy));
	}

	private static void preloadHead(String dyeName) {
		if (HEAD_PNG.containsKey(dyeName) || !HEAD_PNG_PENDING.add(dyeName)) return;
		HEAD_WORKER.execute(() -> {
			try {
				int hb = 2 * headTex;
				int[] px = headPixels(dyeName, headTex), ps = headPixels(dyeName, headSmall()), pb = headPixels(dyeName, hb);
				if (px != null && ps != null && pb != null) {
					HEAD_PNG.put(dyeName, new byte[][] {png(px, headTex, headTex), png(ps, headSmall(), headSmall()), png(pb, hb, hb)});
				} else {
					HEAD_PNG_PENDING.remove(dyeName);
				}
			} catch (Throwable e) {
				HEAD_PNG_PENDING.remove(dyeName);
				LOGGER.warn("[Dyeluxe] Could not preload the {} popup head", dyeName, e);
			}
		});
	}

	private static void loadHead(String dyeName) {
		if (HEADS.containsKey(dyeName) || HEADS_FAILED.contains(dyeName) || !HEADS_LOADING.add(dyeName)) return;
		POOL.execute(() -> {
			NativeImage[] levels = null, small = null, bigL = null;
			int hs = headSmall(), hb = 2 * headTex;
			try {
				byte[][] png = HEAD_PNG.get(dyeName);
				int[] px = png != null ? unpng(png[0]) : headPixels(dyeName, headTex);
				int[] ps = png != null ? unpng(png[1]) : headPixels(dyeName, hs);
				int[] pb = png != null ? unpng(png[2]) : headPixels(dyeName, hb);
				if (px != null && ps != null && pb != null) {
					premultiply(px);
					premultiply(ps);
					premultiply(pb);
					levels = toNative(mipLevels(px, headTex, headTex, false), headTex, headTex, false);
					small = toNative(mipLevels(ps, hs, hs, false), hs, hs, false);
					bigL = toNative(mipLevels(pb, hb, hb, true), hb, hb, false);
				}
			} catch (Throwable e) {
				LOGGER.warn("[Dyeluxe] Could not make the {} popup head", dyeName, e);
			}
			NativeImage[] ready = levels, readySmall = small, readyBig = bigL;
			Minecraft.getInstance().execute(() -> {
				HEADS_LOADING.remove(dyeName);
				if (ready == null || readySmall == null || readyBig == null) {
					HEADS_FAILED.add(dyeName);
				} else {
					String slug = dyeName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
					HEADS.put(dyeName, new HeadTex(register("head_" + slug, ready, headTex / 2f, headTex / 2f, 1, 1),
							register("head_" + slug + "_s", readySmall, hs / 2f, hs / 2f, 1, 1),
							register("head_" + slug + "_b", readyBig, hb / 2f, hb / 2f, 1, 1)));
				}
				tryStart();
			});
		});
	}

	private static int[] headPixels(String dyeName, int size) throws Exception {
		NativeImage ni = DyeHeads.render(dyeName, size);
		if (ni == null) return null;
		try (ni) {
			int w = ni.getWidth(), h = ni.getHeight();
			int[] px = new int[w * h];
			for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) px[y * w + x] = ni.getPixel(x, y);
			return px;
		}
	}

	private static byte[] png(int[] px, int w, int h) throws Exception {
		BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		bi.setRGB(0, 0, w, h, px, 0, w);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(bi, "png", out);
		return out.toByteArray();
	}

	private static int[] unpng(byte[] png) throws Exception {
		BufferedImage bi = ImageIO.read(new ByteArrayInputStream(png));
		return bi.getRGB(0, 0, bi.getWidth(), bi.getHeight(), null, 0, bi.getWidth());
	}

	public static float[] jolt(float fov) {
		if (!playing) return null;
		double d = cardTime(time()) - .15;
		if (d <= 0 || d >= .45) return null;
		double e = Math.pow(1 - d / .45, 2);
		double sx = 62 * e * Math.sin(2 * Math.PI * 3.97 * d), sy = -39 * e * Math.sin(2 * Math.PI * 3.5 * d);
		double tan = Math.tan(Math.toRadians((fov > 1 ? fov : 70) / 2));
		float yaw = (float) -Math.toDegrees(Math.atan(sx / 540 * tan));
		float pitch = (float) Math.toDegrees(Math.atan(-sy / 540 * tan));
		return new float[] {yaw, pitch};
	}

	private static double charge(double t) {
		return Math.pow(seg(t, 1.1, 1.45), 1.8);
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		if (!playing) return;
		Shared p = shared;
		String dyeName = dye;
		double tr = time(), t = cardTime(tr), tx = tr - TEXT_SHIFT, tw = tr - WING_SHIFT, tg = tr - GHOST_SHIFT;
		if (p == null || dyeName == null || t >= TOTAL || dice == TotemDice.Mode.DELETED && tr >= BREAK + BREAK_LIFE) {
			playing = false;
			return;
		}
		releaseHeld(true);
		HeadTex heads = HEADS.get(dyeName);
		var pose = g.pose();
		float u = g.guiHeight() / 1080f;
		pose.pushMatrix();
		pose.translate(g.guiWidth() / 2f, 0);
		pose.scale(u, u);

		int hex = dyeHex;
		int[] c = {hex >> 16 & 255, hex >> 8 & 255, hex & 255};
		int[] light = mix(c, WHITE, .45);
		String name = shortName(dyeName).toUpperCase(Locale.ROOT) + " DYE";

		double st = tab(t, 5.1, .1, SETTLE), fade = 1 - seg(t, 9.7, TOTAL);
		double S = 1 - .347 * st, ay = 250 - 73 * st;
		boolean small = S < (1 + SMALL) / 2;
		boolean popping = t < 1.566 + (TOKEN.length - 1) * F;
		Tex head = heads == null ? null : small ? heads.small() : popping ? heads.big() : heads.full();

		if (dice == TotemDice.Mode.DELETED && tr >= BREAK) {
			if (!broke) {
				broke = true;
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1.0f, 1.0f));
			}
			shatter(g, c, tr - BREAK, ay);
			pose.popMatrix();
			return;
		}

		pose.pushMatrix();
		pose.translate(0, (float) ay);
		pose.scale((float) S, (float) S);

		double ra = seg(t, 1.7, 1.9) * (1 - seg(t, 4.1, 4.7));
		if (ra > 0) {
			pose.pushMatrix();
			pose.scale(520f / 128, 520f / 128);
			draw(g, p.titleGlow, c, fade * ra * .45, false);
			pose.popMatrix();
			for (int i = 0; i < 7; i++) {
				double a = -Math.PI / 2 + (i - 3) * .17 + .03 * Math.sin(t * 1.1 + i * 1.7), len = 430 + 90 * Math.sin(i * 2.3), w = .035 + .02 * (i % 3);
				float k = (float) (len / RAY_L);
				pose.pushMatrix();
				pose.rotate((float) a);
				pose.scale(k, (float) (k * Math.tan(w) / Math.tan(RAY_W)));
				draw(g, p.ray, c, fade * ra, false);
				pose.popMatrix();
			}
		}

		double bandA = .5 * easeOut(seg(tx, 1.7, 2.1));
		if (bandA > 0) {
			pose.pushMatrix();
			pose.translate(0, 188);
			pose.scale(1640f / 256, 152f / 64);
			draw(g, p.band, c, fade * bandA, false);
			pose.popMatrix();
		}

		if (tg > 1.88 && tg < 4.8) {
			double a = .62 * tab(tg, 1.88, .1, GHOST_IN) * tab(tg, 4.1, .05, GHOST_OUT);
			double gps = 18.5;
			text(g, name, 100 * (tg - 3.0), 10 - 3.5 * gps, gps, rgb(light), true, false, fade * a);
		}

		if (tw > 1.83) {
			double wIn = easeOut(seg(tw, 1.83, 2.15));
			double wx = (220 + 196 * wIn + 49 * seg(tw, 2.15, 5.1)) * (1 - .06 * st) + (dice == TotemDice.Mode.DOUBLED ? suffixHalf() : 0);
			double wa = fade * seg(tw, 1.83, 1.9);
			double block = seg(tw, 1.9, 1.97), streak = easeOut(seg(tw, 2.05, 2.35));
			for (int side : new int[] {-1, 1}) {
				boolean left = side < 0;
				pose.pushMatrix();
				pose.translate((float) (side * wx), 180);
				pose.pushMatrix();
				pose.translate(side * 85, 22);
				if (block > 0) draw(g, small ? p.blockSmall : p.block, c, wa * block, left);
				if (streak > 0) {
					float x0 = (float) (side * SIDE_X0);
					pose.pushMatrix();
					pose.translate(x0, 0);
					pose.scale((float) streak, 1);
					pose.translate(-x0, 0);
					draw(g, small ? p.sideStreakSmall : p.sideStreak, c, wa, left);
					pose.popMatrix();
				}
				pose.popMatrix();
				float k = (float) (.6 + .4 * wIn);
				pose.pushMatrix();
				pose.scale(k, k);
				draw(g, small ? p.wingSmall : p.wing, c, wa, left);
				pose.popMatrix();
				pose.popMatrix();
			}
		}

		boolean doubled = dice == TotemDice.Mode.DOUBLED || dice == TotemDice.Mode.DELETED;
		double split = doubled ? 140 * easeOut(seg(t, 1.40, 1.53)) : 0;
		int[] sides = doubled && t > 1.40 ? new int[] {-1, 1} : new int[] {0};

		if (t > .133 && t < 1.58) {
			double y = tab(t, .133, F, FLY_Y), s = tab(t, .133, F, FLY_S), a = .55 + .45 * seg(t, .15, .33);
			int frame = (int) Math.max(0, Math.min(CARD_FRAMES - 1, Math.round((t - 1.1) / CARD_STEP)));
			double ca = fade * a * (1 - seg(t, 1.54, 1.58)), sh = 1 - seg(t, 1.49, 1.55);
			float grow = (float) (1 + .25 * charge(t));
			for (int side : sides) {
			pose.pushMatrix();
			pose.translate((float) (side * split), (float) y);
			pose.rotate((float) Math.toRadians(jitterAt(t) + kick(tr)));
			float kk = (float) (s * (1 + .06 * beat(tr, KICKS, .14)));
			pose.scale(kk, kk);
			cardWithShadow(g, p, p.cards[frame], c, grow, ca, sh);
			pose.popMatrix();
			}
		}

		if (t > 1.52 && t < 1.95) {
			double f = (t - 1.516) / F;
			int j = (int) Math.max(0, Math.min(RING_KEEP - 1, Math.round((f - 1) / 2)));
			int i = 1 + 2 * j;
			Part ring = p.rings[j];
			double k = tab(t, 1.516, F, RING_O) / RING_O[i];
			double am = Math.min(1, tab(t, 1.516, F, RING_A) / RING_A[i]);
			if (ring != null && k > 0 && am > 0) {
				for (int side : sides) for (int q = 0; q < 4; q++) {
					pose.pushMatrix();
					pose.translate((float) (side * split), 0);
					pose.rotate((float) (q * Math.PI / 2));
					pose.scale((float) k, (float) k);
					draw(g, ring, c, fade * am, false);
					pose.popMatrix();
				}
			}
		}

		double ts = tab(t, 1.566, F, TOKEN);
		if (t > 1.62) {
			float k = (float) (1 + .5 * (ts - 1));
			for (int side : sides) {
			pose.pushMatrix();
			pose.translate((float) (side * split), 0);
			pose.scale(k, k);
			cardWithShadow(g, p, small ? p.cardSmall : p.cards[0], c, 1, fade * seg(t, 1.62, 1.67), 1);
			pose.popMatrix();
			}
		}

		Identifier skin = DyeHeads.skinTextureNow(dyeName);
		if (t > 1.566 && ts > 0 && skin != null) {
			double live = seg(t, 2.05, 2.7) * (1 - easeOut(seg(t, 5.1, 6.0))), lt = t - 2.05;
			float spin = (float) (360 * (1 - easeOut(seg(t, 1.566, 2.3))));
			float yaw = (float) (45 + spin + live * 11 * Math.sin(lt * 1.15));
			float pitch = (float) (28 + live * 5 * Math.sin(lt * .85 + 1));
			float roll = (float) (live * 3 * Math.sin(lt * .7));
			float bob = (float) (live * 6 * Math.sin(lt * 1.6));
			for (int side : sides) {
				pose.pushMatrix();
				pose.translate((float) (side * split), bob);
				HeadPip.draw(g, skin, (float) (184 * ts), 380, yaw, pitch, roll, fade);
				pose.popMatrix();
			}
		} else if (t > 1.566 && ts > 0 && head != null) {
			float k = (float) (184 * ts / HEAD_FILL / head.w());
			for (int side : sides) {
				pose.pushMatrix();
				pose.translate((float) (side * split), 0);
				pose.scale(k, k);
				blit(g, head, alpha(fade), false);
				pose.popMatrix();
			}
		}

		if (t > 1.46 && t < 1.67) {
			double L = tab(t, 1.466, F, STREAK) * 1.25, a = 1 - seg(t, 1.58, 1.63);
			pose.pushMatrix();
			pose.scale((float) (L / MID_L), 1);
			draw(g, p.midStreak, c, fade * a, false);
			pose.popMatrix();
		}

		double ga = .5 * seg(tx, 1.75, 2.1);
		if (ga > 0) {
			pose.pushMatrix();
			pose.translate(0, 185);
			pose.scale(760f / 128, 760f * .28f / 128);
			draw(g, p.titleGlow, c, fade * ga, false);
			pose.popMatrix();
		}

		if (tx > 1.72) {
			pose.pushMatrix();
			pose.translate(0, 151);
			float sc = (float) popScale(tx, 1.72, 1.86, 1.95, .85, 1.25);
			pose.scale(sc, sc);
			text(g, lootshared ? "YOU LOOTSHARED" : "YOU FOUND", 0, -21, 6, lootshared ? 0xFFAA00 : 0xFFFFFF, false, true, fade * seg(tx, 1.72, 1.8));
			pose.popMatrix();
		}
		if (tr > REVEAL_T) {
			pose.pushMatrix();
			pose.translate(0, 215);
			float sc = (float) popScale(tr, REVEAL_T, REVEAL_T + .14, REVEAL_T + .27, .9, 1.15);
			pose.scale(sc, sc);
			if (doubled) {
				Font font = Minecraft.getInstance().font;
				double wn = font.width(Component.literal(name).withStyle(ChatFormatting.BOLD)) * 7.0, ws = suffixHalf() * 2;
				double a = fade * seg(tr, REVEAL_T, REVEAL_T + .08);
				text(g, name, -ws / 2, -25, 7, DyeluxeText.textColor(hex), true, true, a);
				text(g, " x2", wn / 2, -25, 7, 0xFFAA00, true, true, a);
			} else
			text(g, name, 0, -25, 7, DyeluxeText.textColor(hex), true, true, fade * seg(tr, REVEAL_T, REVEAL_T + .08));
			pose.popMatrix();
		}
		pose.popMatrix();

		for (Shard sh : SHARDS) {
			double tt = t - 1.75;
			if (tt <= 0 || tt > sh.life) continue;
			double R = sh.rmax * (1 - Math.exp(-tt / .04)) + 40 * tt;
			double x = Math.cos(sh.ang) * R, y = ay + Math.sin(sh.ang) * R * .8 + 70 * tt * tt;
			double a = (1 - seg(tt, sh.life - .25, sh.life)) * fade * seg(tt, 0, .01);
			pose.pushMatrix();
			pose.translate((float) x, (float) y);
			pose.rotate((float) (sh.rot + sh.vr * tt));
			double flip = Math.cos(sh.rot * 3 + tt * (6 + Math.abs(sh.vr) * 2));
			pose.scale((float) (sh.size / 16), (float) (sh.size / 16 * Math.max(.12, Math.abs(flip))));
			double lit = flip > 0 ? .25 + .75 * flip : .25 * -flip;
			draw(g, p.tri, mix(mix(c, light, .5 + .5 * sh.tint), WHITE, lit * .7), a, false);
			pose.popMatrix();
		}
		if (t > 1.9 && t < TOTAL) {
			pose.pushMatrix();
			pose.translate(0, (float) ay);
			pose.scale((float) S, (float) S);
			for (int i = 0; i < 12; i++) {
				double ph = (t * (1.3 + (i * 7 % 5) * .25) + i * .61) % 2.2;
				if (ph > 1) continue;
				double ang = i * 2.399 + .4, d = 120 + (i * 37 % 60);
				double z = Math.sin(ph * Math.PI) * (5 + i % 3 * 2) * seg(t, 1.9, 2.3) * fade;
				if (z < .5) continue;
				int col = (int) Math.round(Math.sin(ph * Math.PI) * 255 * fade) << 24 | (i % 3 == 0 ? 0xFFFFFF : rgb(mix(light, WHITE, .5)));
				pose.pushMatrix();
				pose.translate((float) (Math.cos(ang) * d * 1.25), (float) (Math.sin(ang) * d * .85));
				pose.rotate((float) (t * .8 + i));
				g.fill(Math.round((float) -z), -1, Math.round((float) z), 1, col);
				g.fill(-1, Math.round((float) -z), 1, Math.round((float) z), col);
				g.fill(-2, -2, 2, 2, col);
				pose.popMatrix();
			}
			pose.popMatrix();
		}
		pose.popMatrix();
	}

	private static void cardWithShadow(GuiGraphicsExtractor g, Shared p, Part card, int[] c, float grow, double a, double sh) {
		var pose = g.pose();
		if (sh > 0) {
			pose.pushMatrix();
			pose.translate(4, 18);
			pose.scale(grow, grow);
			draw(g, p.shadow, c, a * sh, false);
			pose.popMatrix();
		}
		pose.pushMatrix();
		pose.scale(grow, grow);
		draw(g, card, c, a, false);
		pose.popMatrix();
	}

	private static void draw(GuiGraphicsExtractor g, Part p, int[] dyeColour, double a, boolean mirror) {
		if (p == null) return;
		double k = clamp(a);
		int A = (int) Math.round(k * 255);
		if (A == 0) return;
		if (p.tint != null) {
			blit(g, p.tint, A << 24 | (int) Math.round(dyeColour[0] * k) << 16 | (int) Math.round(dyeColour[1] * k) << 8 | (int) Math.round(dyeColour[2] * k), mirror);
		}
		if (p.white != null) blit(g, p.white, A << 24 | A << 16 | A << 8 | A, mirror);
	}

	private static void blit(GuiGraphicsExtractor g, Tex t, int color, boolean mirror) {
		if (t == null || (color >>> 24) == 0) return;
		var pose = g.pose();
		pose.pushMatrix();
		pose.scale(t.sx, t.sy);
		pose.translate(mirror ? -(t.w - t.ox) : -t.ox, -t.oy);
		if (Math.abs(pose.m01) < 1e-5f && Math.abs(pose.m10) < 1e-5f) {
			float gs = Minecraft.getInstance().getWindow().getHeight() / (float) g.guiHeight();
			pose.m20 = Math.round(pose.m20 * gs) / gs;
			pose.m21 = Math.round(pose.m21 * gs) / gs;
		}
		g.blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, t.id, 0, 0, mirror ? t.w : 0f, 0f, t.w, t.h,
				mirror ? -t.w : t.w, t.h, t.w, t.h, color);
		pose.popMatrix();
	}

	private static void text(GuiGraphicsExtractor g, String s, double cx, double y, double ps, int rgb, boolean bold, boolean shadow, double alpha) {
		if (alpha < .02) return;
		Font font = Minecraft.getInstance().font;
		MutableComponent c = Component.literal(s);
		if (bold) c = c.withStyle(ChatFormatting.BOLD);
		int w = font.width(c);
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate((float) cx, (float) y);
		pose.scale((float) ps, (float) ps);
		pose.translate(-(w - 1) / 2f, 0);
		g.text(font, c, 0, 0, (int) Math.round(Math.min(1, alpha) * 255) << 24 | rgb & 0xFFFFFF, shadow);
		pose.popMatrix();
	}

	private static double jitterAt(double t) {
		if (t < .5) return 0;
		if (t < .55) return JIT[0] * seg(t, .5, .55);
		double f = (t - .55) * 60;
		int i = (int) Math.min(JIT.length - 2, Math.floor(f));
		double k = clamp(f - i);
		return JIT[i] + (JIT[i + 1] - JIT[i]) * k;
	}

	private static Graphics2D gfx(BufferedImage bi) {
		Graphics2D g = bi.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
		return g;
	}

	private static int[] px(BufferedImage bi) {
		return ((DataBufferInt) bi.getRaster().getDataBuffer()).getData();
	}

	private static Path2D poly(double[][] pts) {
		Path2D p = new Path2D.Double();
		p.moveTo(pts[0][0], pts[0][1]);
		for (int i = 1; i < pts.length; i++) p.lineTo(pts[i][0], pts[i][1]);
		p.closePath();
		return p;
	}

	private static double[][] scalePts(double[][] base, double k) {
		double[][] out = new double[base.length][];
		for (int i = 0; i < base.length; i++) out[i] = new double[] {base[i][0] * k, base[i][1] * k};
		return out;
	}

	private static double[] centre(double[][] p) {
		double x = 0, y = 0;
		for (double[] q : p) {
			x += q[0];
			y += q[1];
		}
		return new double[] {x / p.length, y / p.length};
	}

	private static double[][] lerpPts(double[][] p, double k) {
		double[] c = centre(p);
		double[][] out = new double[p.length][];
		for (int i = 0; i < p.length; i++) out[i] = new double[] {c[0] + (p[i][0] - c[0]) * k, c[1] + (p[i][1] - c[1]) * k};
		return out;
	}

	private static Path2D bulgePath(double[][] p, double b) {
		double[] c = centre(p);
		Path2D path = new Path2D.Double();
		path.moveTo(p[0][0], p[0][1]);
		for (int i = 0; i < 4; i++) {
			double[] a = p[i], e = p[(i + 1) % 4];
			double mx = (a[0] + e[0]) / 2, my = (a[1] + e[1]) / 2;
			path.quadTo(mx + (mx - c[0]) * b, my + (my - c[1]) * b, e[0], e[1]);
		}
		path.closePath();
		return path;
	}

	private static float[] mask(Shape s, int w, int h, double ox, double oy, double r) {
		BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = gfx(bi);
		g.translate(ox, oy);
		g.scale(r, r);
		g.setColor(Color.WHITE);
		g.fill(s);
		g.dispose();
		int[] p = px(bi);
		float[] m = new float[w * h];
		for (int i = 0; i < m.length; i++) m[i] = (p[i] >>> 24) / 255f;
		return m;
	}

	private static void blur(float[] a, int w, int h, int r) {
		if (r < 1) return;
		float[] tmp = new float[a.length];
		float inv = 1f / (2 * r + 1);
		for (int pass = 0; pass < 3; pass++) {
			for (int y = 0; y < h; y++) {
				int row = y * w;
				float sum = 0;
				for (int x = -r; x <= r; x++) sum += a[row + Math.max(0, Math.min(w - 1, x))];
				for (int x = 0; x < w; x++) {
					tmp[row + x] = sum * inv;
					sum += a[row + Math.min(w - 1, x + r + 1)] - a[row + Math.max(0, x - r)];
				}
			}
			for (int x = 0; x < w; x++) {
				float sum = 0;
				for (int y = -r; y <= r; y++) sum += tmp[Math.max(0, Math.min(h - 1, y)) * w + x];
				for (int y = 0; y < h; y++) {
					a[y * w + x] = sum * inv;
					sum += tmp[Math.min(h - 1, y + r + 1) * w + x] - tmp[Math.max(0, y - r) * w + x];
				}
			}
		}
	}

	private static void compose(BufferedImage base, BufferedImage top, float[] m) {
		int[] b = px(base), s = px(top);
		for (int i = 0; i < b.length; i++) {
			int sp = s[i];
			float sa = (sp >>> 24) / 255f * m[i];
			if (sa <= 0) continue;
			int d = b[i];
			float da = (d >>> 24) / 255f, oa = sa + da * (1 - sa);
			int out = Math.round(oa * 255) << 24;
			for (int sh = 0; sh <= 16; sh += 8) {
				float sc = sp >> sh & 255, dc = d >> sh & 255;
				out |= Math.min(255, Math.round((sc * sa + dc * da * (1 - sa)) / oa)) << sh;
			}
			b[i] = out;
		}
	}

	private static final java.util.concurrent.Semaphore CARD_SLOTS = new java.util.concurrent.Semaphore(2);

	private static Img cardJob(Supplier<Img> make) {
		CARD_SLOTS.acquireUninterruptibly();
		try {
			return make.get();
		} finally {
			CARD_SLOTS.release();
		}
	}

	private static Img card(double charge, double bulge, double white, double r) {
		int[] c = CR;
		double grow = 1 + .25 * charge;
		int S = (int) Math.ceil(240 * r);
		double o0 = S / 2.0;
		BufferedImage bi = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
		double[][] o = CARD_OUT, p = scalePts(CARD_IN, 1.22);
		double ch = Math.max(charge, white);

		Graphics2D g = gfx(bi);
		g.translate(o0, o0);
		g.scale(r, r);
		Shape frame = bulgePath(o, bulge), card = bulgePath(p, bulge);
		int[] rim = mix(c, BLACK, .55), rimLit = mix(c, CW, .6);
		g.setStroke(new BasicStroke((float) (10 / grow), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f));
		g.setColor(col(ch > 0 ? mix(rim, CW, ch) : rim, 1));
		g.draw(frame);
		g.setStroke(new BasicStroke((float) (3 / grow), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f));
		g.setColor(col(mix(rimLit, CW, ch), 1));
		g.draw(frame);
		g.setPaint(new LinearGradientPaint(-75f, -75f, 75f, 75f, new float[] {0f, .45f, 1f}, new Color[] {
				col(mix(c, CW, .38 + .5 * charge), 1), col(mix(c, CW, .55 * charge), 1), col(mix(mix(c, BLACK, .38), CW, .55 * charge), 1)}));
		g.fill(card);
		g.dispose();

		BufferedImage in = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
		Graphics2D gi = gfx(in);
		gi.translate(o0, o0);
		gi.scale(r, r);
		int[] pale = mix(c, CW, .7), light = mix(c, CW, .45);
		gi.setStroke(new BasicStroke((float) (16 / grow), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f));
		gi.setPaint(new LinearGradientPaint(-70f, -70f, 70f, 70f, new float[] {0f, .5f, 1f},
				new Color[] {col(CW, .6), col(CW, 0), new Color(0, 0, 0, 110)}));
		gi.draw(card);
		gi.setStroke(new BasicStroke((float) (1.6 / grow)));
		gi.setColor(col(pale, .75));
		gi.draw(bulgePath(lerpPts(p, .86), bulge));
		double[] cg = centre(p);
		gi.setPaint(new LinearGradientPaint(0f, (float) (cg[1] - 80), 0f, (float) (cg[1] + 5), new float[] {0f, 1f},
				new Color[] {col(CW, .38), col(CW, 0)}));
		gi.fill(new java.awt.geom.Ellipse2D.Double(cg[0] - 150, cg[1] - 205, 300, 215));
		if (charge > 0) {
			float gr = 95f;
			gi.setPaint(new RadialGradientPaint(0f, 0f, gr, new float[] {0f, .45f, 1f},
					new Color[] {col(CW, .95 * charge), col(pale, .8 * charge), col(light, 0)}));
			gi.fill(new Rectangle2D.Double(-gr, -gr, 2 * gr, 2 * gr));
		}
		gi.setColor(col(CW, .55));
		double[] cc = centre(p);
		for (int a : new int[] {0, 2}) {
			double[] q = p[a];
			double dx = cc[0] - q[0], dy = cc[1] - q[1], b = .42;
			gi.fill(poly(new double[][] {
					{q[0] + dx * .08, q[1] + dy * .08},
					{q[0] + dx * b + dy * .07, q[1] + dy * b - dx * .07},
					{q[0] + dx * (b + .05), q[1] + dy * (b + .05)}}));
		}
		if (white > 0) {
			gi.setColor(col(CW, white));
			gi.fill(card);
		}
		gi.dispose();
		compose(bi, in, mask(card, S, S, o0, o0, r));
		return new Img(bi, (float) o0, (float) o0, (float) (1 / r), (float) (1 / r), false);
	}

	private static Img shadow() {
		int S = 320;
		double o0 = S / 2.0;
		float[] m = mask(poly(scalePts(CARD_OUT, 1.03)), S, S, o0, o0, 1);
		blur(m, S, S, 14);
		BufferedImage bi = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
		int[] bp = px(bi);
		for (int i = 0; i < bp.length; i++) bp[i] = Math.round(m[i] * .5f * 255) << 24;
		return new Img(bi, (float) o0, (float) o0, 1, 1, false);
	}

	private record Stop(double f, double r, double g, double b, double a) {
		static Stop of(double f, int[] c, double a) {
			return new Stop(f, c[0] / 255.0, c[1] / 255.0, c[2] / 255.0, clamp(a));
		}
	}

	private static void gradient(Stop[] stops, double f, double[] out) {
		Stop a = stops[0], b = stops[0];
		double k = 0;
		if (f > stops[0].f) {
			a = b = stops[stops.length - 1];
			for (int i = 1; i < stops.length; i++) {
				if (f <= stops[i].f) {
					a = stops[i - 1];
					b = stops[i];
					k = b.f - a.f <= 0 ? 1 : (f - a.f) / (b.f - a.f);
					break;
				}
			}
		}
		out[0] = a.r + (b.r - a.r) * k;
		out[1] = a.g + (b.g - a.g) * k;
		out[2] = a.b + (b.b - a.b) * k;
		out[3] = a.a + (b.a - a.a) * k;
	}

	private static Img ring(int i) {
		double ro = RING_O[i], ri = RING_I[i], a = RING_A[i];
		if (ro <= 1 || a <= 0) return null;
		int[] c = CR;
		double t = 1.516 + i * F;
		double hz = (1 - seg(t, 1.59, 1.62)) * a;
		int[] pale = mix(c, CW, .7), light = mix(c, CW, .45);
		double lo = Math.max(0, ri - 14), hi = ro + 22, span = hi - lo, m = ri < 1 ? 0 : (ri + ro) / 2;
		Stop[] band;
		if (ri < 1) {
			band = new Stop[] {Stop.of(0, CW, a), Stop.of(clamp(ro * .6 / span), CW, a),
					Stop.of(clamp((ro - lo) / span), pale, .85 * a), Stop.of(1, light, 0)};
		} else {
			band = new Stop[] {Stop.of(0, light, 0), Stop.of(clamp((ri - lo) / span), pale, .85 * a), Stop.of(clamp((m - lo) / span), CW, a),
					Stop.of(clamp((ro - lo) / span), pale, .85 * a), Stop.of(1, light, 0)};
		}
		Stop[] haze = {Stop.of(0, pale, .15 * hz), Stop.of(1, light, .45 * hz)};
		double sc = Math.min(SCREEN, 440 / hi);
		int n = (int) Math.ceil(hi * sc) + 1;
		BufferedImage bi = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
		int[] bp = px(bi);
		double[] top = new double[4], bot = new double[4];
		for (int y = 0; y < n; y++) {
			for (int x = 0; x < n; x++) {
				double r = Math.hypot(x + .5, y + .5) / sc;
				bot[3] = 0;
				if (ri > 0 && hz > 0 && r < ri) gradient(haze, r / ri, bot);
				top[3] = 0;
				if (r < hi) gradient(band, (r - lo) / span, top);
				double oa = top[3] + bot[3] * (1 - top[3]);
				if (oa <= 0) continue;
				int out = (int) Math.round(oa * 255) << 24;
				for (int k = 0; k < 3; k++) {
					double v = (top[k] * top[3] + bot[k] * bot[3] * (1 - top[3])) / oa;
					out |= (int) Math.round(v * 255) << (16 - 8 * k);
				}
				bp[y * n + x] = out;
			}
		}
		return new Img(bi, 0, 0, (float) (1 / sc), (float) (1 / sc), false);
	}

	private static Img wing(double size, int ss) {
		int[] c = CR;
		double r = SCREEN * size * ss;
		int W = 320, H = 300;
		BufferedImage bi = hiRes(W, H, r, r);
		Graphics2D g = gfx(bi);
		g.scale(r, r);
		g.translate(W / 2.0, H / 2.0);
		g.transform(new AffineTransform(1, 0, -.25, 1, 0, 0));
		int[] edge = mix(c, BLACK, .5), pale = mix(c, CW, .7), light = mix(c, CW, .45);
		double[][] seven = {{-78, -92}, {56, -92}, {-14, 104}, {-40, 104}, {22, -68}, {-70, -68}};
		double[][] bolt = {{64, -106}, {46, -52}, {66, -48}, {32, 26}, {52, 28}, {4, 102}, {20, 38}, {0, 36}, {36, -42}, {18, -46}, {42, -102}};
		double[][] spike = {{-70, -92}, {-106, -120}, {-82, -86}, {-98, -72}, {-62, -70}};
		for (double[][] pts : new double[][][] {bolt, seven, spike}) {
			Path2D s = poly(pts);
			g.setPaint(new LinearGradientPaint(-60f, -100f, 40f, 100f, new float[] {0f, .5f, 1f},
					new Color[] {col(mix(pale, CW, .35), 1), col(light, 1), col(mix(c, BLACK, .12), 1)}));
			g.fill(s);
			java.awt.Shape clip = g.getClip();
			g.clip(s);
			g.setStroke(new BasicStroke(9f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f));
			g.setPaint(new LinearGradientPaint(-60f, -100f, 40f, 100f, new float[] {0f, 1f}, new Color[] {col(CW, .7), col(CW, .15)}));
			g.draw(s);
			g.setClip(clip);
			g.setStroke(new BasicStroke(7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f));
			g.setColor(col(edge, 1));
			g.draw(s);
		}
		g.setColor(col(pale, 1));
		g.fill(poly(new double[][] {{-46, 8}, {-30, -10}, {-30, 26}}));
		g.dispose();
		return hiImg(bi, W / 2f, H / 2f, r, r);
	}

	private static double lx(double y) {
		return 18 - .38 * y;
	}

	private static Img block(double size, int ss) {
		double r = SCREEN * size * ss;
		int W = 220, H = 110;
		float ox = 10, oy = 55;
		BufferedImage bi = hiRes(W, H, r, r);
		Graphics2D g = gfx(bi);
		g.scale(r, r);
		g.translate(ox, oy);
		int[] edge = mix(CR, BLACK, .25);
		g.setPaint(new LinearGradientPaint((float) lx(0) + 40, 0f, (float) lx(0) + 115, 0f, new float[] {0f, .5f, 1f},
				new Color[] {col(edge, 1), col(edge, .6), col(edge, 0)}));
		g.fill(poly(new double[][] {{lx(-48), -48}, {lx(-48) + 160, -48}, {lx(49) + 160, 49}, {lx(49), 49}}));
		g.dispose();
		return hiImg(bi, ox, oy, r, r);
	}

	private static Img sideStreak(double size, int ss) {
		double rx = SCREEN * size * ss, ry = SCREEN * size * ss;
		int W = 420, H = 50;
		float oy = 35;
		BufferedImage bi = hiRes(W, H, rx, ry);
		Graphics2D g = gfx(bi);
		g.scale(rx, ry);
		g.translate(0, oy);
		int[] pale = mix(CR, CW, .7), light = mix(CR, CW, .45);
		double x0 = SIDE_X0, len = SIDE_LEN, tip = x0 + len;
		g.setPaint(new LinearGradientPaint((float) x0, 0f, (float) tip, 0f, new float[] {0f, .25f, .6f, 1f},
				new Color[] {col(CW, .95), col(pale, .95), col(light, .55), col(light, 0)}));
		g.fill(poly(new double[][] {{lx(-31), -31}, {tip, -12}, {tip, -9}, {lx(12), 12}}));
		double hx = x0 + len * .7;
		g.setPaint(new LinearGradientPaint((float) x0, 0f, (float) hx, 0f, new float[] {0f, 1f}, new Color[] {col(CW, .9), col(CW, 0)}));
		g.fill(poly(new double[][] {{lx(-31), -31}, {hx, -19}, {hx, -17}, {lx(-26), -26}}));
		g.dispose();
		return hiImg(bi, 0, oy, rx, ry);
	}

	private static Img midStreak() {
		double rx = SS, ry = SCREEN * SS;
		int W = 940, H = 60;
		float ox = 470, oy = 40;
		double L = MID_L;
		BufferedImage bi = hiRes(W, H, rx, ry);
		Graphics2D g = gfx(bi);
		g.scale(rx, ry);
		g.translate(ox, oy);
		int[] pale = mix(CR, CW, .7), light = mix(CR, CW, .45);
		g.setPaint(new LinearGradientPaint((float) -L, 0f, (float) L, 0f, new float[] {0f, .3f, .5f, .7f, 1f},
				new Color[] {col(light, 0), col(pale, .7), col(CW, 1), col(pale, .7), col(light, 0)}));
		Path2D s = new Path2D.Double();
		s.moveTo(-L, -8);
		s.quadTo(0, -48, L, -8);
		s.lineTo(L, -6);
		s.quadTo(0, 22, -L, -6);
		s.closePath();
		g.fill(s);
		g.setColor(col(CW, 1));
		g.fill(new Rectangle2D.Double(-L * .5, -16, L, 4));
		g.dispose();
		return hiImg(bi, ox, oy, rx, ry);
	}

	private static Img ray() {
		double r = SCREEN, pad = 4;
		double half = RAY_L * Math.sin(RAY_W) + pad;
		int W = (int) Math.ceil((RAY_L + 2 * pad) * r), H = (int) Math.ceil(2 * half * r);
		float ox = (float) (pad * r), oy = H / 2f;
		BufferedImage bi = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = gfx(bi);
		g.translate(ox, oy);
		g.scale(r, r);
		int[] pale = mix(CR, CW, .7), light = mix(CR, CW, .45);
		g.setPaint(new RadialGradientPaint(0f, 0f, (float) RAY_L, new float[] {0f, .4f, 1f},
				new Color[] {col(pale, .34), col(light, .14), col(light, 0)}));
		Path2D s = new Path2D.Double();
		s.moveTo(0, 0);
		for (int q = 0; q <= 16; q++) {
			double th = -RAY_W + 2 * RAY_W * q / 16;
			s.lineTo(RAY_L * Math.cos(th), RAY_L * Math.sin(th));
		}
		s.closePath();
		g.fill(s);
		g.dispose();
		return new Img(bi, ox, oy, (float) (1 / r), (float) (1 / r), false);
	}

	private static Img titleGlow() {
		int S = 128;
		BufferedImage bi = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = gfx(bi);
		int[] pale = mix(CR, CW, .7);
		g.setPaint(new RadialGradientPaint(S / 2f, S / 2f, S / 2f, new float[] {0f, 1f}, new Color[] {col(pale, 1), col(pale, 0)}));
		g.fillRect(0, 0, S, S);
		g.dispose();
		return new Img(bi, S / 2f, S / 2f, 1, 1, false);
	}

	private static Img triangle() {
		int S = 64;
		BufferedImage bi = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = gfx(bi);
		g.setColor(col(CR, 1));
		g.fill(poly(new double[][] {{32, 0}, {64, 64}, {0, 64}}));
		g.dispose();
		return new Img(bi, 32, 32, .5f, .5f, true);
	}

	private static Img band() {
		int W = 256, H = 64;
		BufferedImage bi = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
		int[] bp = px(bi);
		for (int y = 0; y < H; y++) {
			double vy = Math.min(1, Math.min(y + .5, H - y - .5) / 6);
			for (int x = 0; x < W; x++) {
				double f = (x + .5) / W;
				double vx = f < .3 ? f / .3 : f > .7 ? (1 - f) / .3 : 1;
				bp[y * W + x] = (int) Math.round(vx * vy * 255) << 24;
			}
		}
		return new Img(bi, W / 2f, H / 2f, 1, 1, false);
	}

	private static BufferedImage hiRes(int w, int h, double rx, double ry) {
		return new BufferedImage((int) Math.round(w * rx), (int) Math.round(h * ry), BufferedImage.TYPE_INT_ARGB);
	}

	private static Img hiImg(BufferedImage bi, float ox, float oy, double rx, double ry) {
		return new Img(bi, (float) (ox * rx), (float) (oy * ry), (float) (1 / rx), (float) (1 / ry), false);
	}

	private static final int SS = 4;

	private static Img shrink(Img im) {
		return shrink(im, SS);
	}

	private static Img big(Img im) {
		Img s = shrink(im, 2);
		return new Img(s.bi, s.ox, s.oy, s.sx, s.sy, true);
	}

	private static Img shrink(Img im, int SS) {
		int W = im.bi.getWidth(), w = Math.max(1, W / SS), h = Math.max(1, im.bi.getHeight() / SS), n = SS * SS;
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		int[] s = px(im.bi), o = px(out);
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				long a = 0, r = 0, g = 0, b = 0;
				for (int j = 0; j < SS; j++) {
					int row = (y * SS + j) * W + x * SS;
					for (int i = 0; i < SS; i++) {
						int v = s[row + i], al = v >>> 24;
						if (al == 0) continue;
						a += al;
						r += (v >> 16 & 255) * al;
						g += (v >> 8 & 255) * al;
						b += (v & 255) * al;
					}
				}
				if (a == 0) continue;
				o[y * w + x] = (int) ((a + n / 2) / n) << 24 | (int) (r / a) << 16 | (int) (g / a) << 8 | (int) (b / a);
			}
		}
		return new Img(out, im.ox / SS, im.oy / SS, im.sx * SS, im.sy * SS, im.mips);
	}
	private static Layers prepare(Img im) {
		if (im == null) return null;
		int W = im.bi.getWidth(), H = im.bi.getHeight();
		int[] p = px(im.bi);
		int x0 = W, y0 = H, x1 = -1, y1 = -1;
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				if ((p[y * W + x] >>> 24) == 0) continue;
				if (x < x0) x0 = x;
				if (x > x1) x1 = x;
				if (y < y0) y0 = y;
				if (y > y1) y1 = y;
			}
		}
		if (x1 < 0) return null;
		x0 = Math.max(0, x0 - 2);
		y0 = Math.max(0, y0 - 2);
		x1 = Math.min(W - 1, x1 + 2);
		y1 = Math.min(H - 1, y1 + 2);
		if (im.mips) {
			if ((x1 - x0 + 1) % 2 != 0) { if (x1 < W - 1) x1++; else if (x0 > 0) x0--; }
			if ((y1 - y0 + 1) % 2 != 0) { if (y1 < H - 1) y1++; else if (y0 > 0) y0--; }
		}
		int w = x1 - x0 + 1, h = y1 - y0 + 1;
		int[] tint = new int[w * h], white = new int[w * h];
		boolean anyWhite = false;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int v = p[(y + y0) * W + x + x0], a = v >>> 24;
				if (a == 0) continue;
				int d = ((v >> 16 & 255) * a + 127) / 255, wv = ((v >> 8 & 255) * a + 127) / 255;
				tint[y * w + x] = a << 24 | d << 16 | d << 8 | d;
				white[y * w + x] = wv << 16 | wv << 8 | wv;
				if (wv > 0) anyWhite = true;
			}
		}
		NativeImage[] t = toNative(mipLevels(tint, w, h, im.mips), w, h, false);
		NativeImage[] wl = anyWhite ? toNative(mipLevels(white, w, h, im.mips), w, h, true) : null;
		return new Layers(t, wl, im.ox - x0, im.oy - y0, im.sx, im.sy);
	}

	private static List<int[]> mipLevels(int[] px, int w, int h, boolean mips) {
		List<int[]> out = new ArrayList<>();
		out.add(px);
		while (mips && out.size() < 6 && Math.min(w, h) / 2 >= 8) {
			int nw = w / 2, nh = h / 2;
			int[] s = out.get(out.size() - 1), d = new int[nw * nh];
			for (int y = 0; y < nh; y++) {
				for (int x = 0; x < nw; x++) {
					int i = 2 * y * w + 2 * x;
					int p0 = s[i], p1 = s[i + 1], p2 = s[i + w], p3 = s[i + w + 1];
					int v = 0;
					for (int sh = 0; sh <= 24; sh += 8) {
						int sum = (p0 >>> sh & 255) + (p1 >>> sh & 255) + (p2 >>> sh & 255) + (p3 >>> sh & 255);
						v |= (sum + 2) / 4 << sh;
					}
					d[y * nw + x] = v;
				}
			}
			out.add(d);
			w = nw;
			h = nh;
		}
		return out;
	}

	private static NativeImage[] toNative(List<int[]> levels, int w, int h, boolean white) {
		NativeImage[] out = new NativeImage[levels.size()];
		for (int l = 0; l < out.length; l++) {
			int lw = Math.max(1, w >> l), lh = Math.max(1, h >> l);
			int[] px = levels.get(l);
			NativeImage ni = new NativeImage(lw, lh, true);
			for (int y = 0; y < lh; y++) {
				for (int x = 0; x < lw; x++) {
					int v = px[y * lw + x];
					if (white) v = (v & 0xFFFFFF) == 0 ? 0 : 1 << 24 | v & 0xFFFFFF;
					ni.setPixel(x, y, v);
				}
			}
			out[l] = ni;
		}
		return out;
	}

	private static void premultiply(int[] px) {
		for (int i = 0; i < px.length; i++) {
			int argb = px[i], a = argb >>> 24;
			if (a == 255) continue;
			int r = ((argb >> 16 & 255) * a + 127) / 255, g = ((argb >> 8 & 255) * a + 127) / 255, b = ((argb & 255) * a + 127) / 255;
			px[i] = a << 24 | r << 16 | g << 8 | b;
		}
	}

	static String shortName(String dyeName) {
		return dyeName.endsWith(" Dye") ? dyeName.substring(0, dyeName.length() - 4) : dyeName;
	}

	private static double clamp(double v) {
		return Math.max(0, Math.min(1, v));
	}

	private static double seg(double t, double a, double b) {
		return clamp((t - a) / (b - a));
	}

	private static double easeOut(double x) {
		return 1 - Math.pow(1 - x, 3);
	}

	private static double easeInOut(double x) {
		return x < .5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2;
	}

	private static double popScale(double t, double t0, double tPeak, double tEnd, double s0, double sPeak) {
		if (t < tPeak) return s0 + (sPeak - s0) * easeOut(seg(t, t0, tPeak));
		return sPeak + (1 - sPeak) * easeInOut(seg(t, tPeak, tEnd));
	}

	private static double tab(double t, double t0, double dt, double[] arr) {
		double f = (t - t0) / dt;
		if (f <= 0) return arr[0];
		if (f >= arr.length - 1) return arr[arr.length - 1];
		int i = (int) Math.floor(f);
		double k = f - i;
		return arr[i] + (arr[i + 1] - arr[i]) * k;
	}

	private static int[] mix(int[] a, int[] b, double t) {
		return new int[] {(int) Math.round(a[0] + (b[0] - a[0]) * t), (int) Math.round(a[1] + (b[1] - a[1]) * t), (int) Math.round(a[2] + (b[2] - a[2]) * t)};
	}

	private static Color col(int[] c, double a) {
		return new Color(c[0], c[1], c[2], (int) Math.round(clamp(a) * 255));
	}

	private static int rgb(int[] c) {
		return c[0] << 16 | c[1] << 8 | c[2];
	}

	private static int alpha(double a) {
		int v = (int) Math.round(clamp(a) * 255);
		return v << 24 | v << 16 | v << 8 | v;
	}
}
