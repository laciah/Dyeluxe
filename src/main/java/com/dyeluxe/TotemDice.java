package com.dyeluxe;

import org.joml.Matrix3x2fStack;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public final class TotemDice {
	public enum Mode { NONE, DOUBLED, DELETED }

	private static Mode next = Mode.NONE;
	private static Mode mode = Mode.NONE;
	private static String dye;
	private static String lastPop;

	public static final float GAP = 0.32f;
	public static final float DOUBLE_SIZE = 0.75f;

	public static float depth(int ticksLeft, float partial) {
		return 10 - 9 * (float) Math.sin(curve((40 - ticksLeft + partial) / 40f) * Math.PI);
	}

	public static final float PEAK = peak();

	private static float peak() {
		float lo = 0, hi = 0.5f;
		for (int i = 0; i < 40; i++) {
			float m = (lo + hi) / 2;
			if (curve(m) < 0.44f) lo = m;
			else hi = m;
		}
		return hi;
	}

	private static float curve(float f) {
		float f2 = f * f, f3 = f * f2;
		return 10.25f * f3 * f2 - 24.95f * f2 * f2 + 25.5f * f3 - 13.8f * f2 + 4.0f * f;
	}

	private TotemDice() {}

	static void init() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("dyeluxe", "totem_shatter"), TotemDice::render);
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("dyeluxe", "totem_lootshare"), TotemDice::lootBurst);
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			String d = shotDye;
			if (d == null || client.player == null) return;
			var act = client.player.itemActivation();
			if (!act.isActive()) {
				shotDye = null;
				return;
			}
			if (40 - act.ticks() >= (mode == Mode.DELETED ? SHOT_DELETED : SHOT_TICK)) {
				shotDye = null;
				AutoScreenshot.take(d);
			}
		});
	}

	private static volatile String shotDye;
	private static final int SHOT_TICK = 11, SHOT_DELETED = (int) Math.floor(peak() * 40);

	static void play(Minecraft client, ItemStack stack, String dyeName, Mode m) {
		next = m;
		if (m == Mode.DELETED) loadFace(dyeName);
		client.player.displayItemActivation(stack);
		dye = dyeName;
		shotDye = dyeName;
		lastPop = mode == Mode.NONE ? dyeName : null;
	}

	static boolean late(String dyeName, boolean doubled) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || mode != Mode.NONE || !dyeName.equals(lastPop)) return false;
		var act = client.player.itemActivation();
		if (!act.isActive() || (40 - act.ticks()) / 40f >= PEAK) return false;
		lastPop = null;
		mode = doubled ? Mode.DOUBLED : Mode.DELETED;
		if (mode == Mode.DELETED) loadFace(dyeName);
		return true;
	}

	public static void onActivation() {
		mode = next;
		next = Mode.NONE;
		loot = nextLoot;
		nextLoot = false;
		lastPop = null;
		shatterAt = 0;
		shotDye = null;
	}

	public static Mode mode() {
		return mode;
	}

	public static boolean pastPeak(int ticksLeft, float partial) {
		return 40 - ticksLeft + partial >= PEAK * 40;
	}

	private static volatile int[] face;
	private static String faceDye;
	private static volatile long shatterAt;
	private static final float[] headX = new float[2];
	private static float headY, headSize;
	private static java.util.List<BlockBreak.Bit> bits;

	private static void loadFace(String dyeName) {
		if (dyeName.equals(faceDye) && face != null) return;
		faceDye = dyeName;
		face = null;
		DyeHeads.facesAsync(dyeName, px -> {
			if (dyeName.equals(faceDye)) face = px;
		});
	}

	public static void shatter(float offX, float offY) {
		if (shatterAt != 0) return;
		float f5 = curve(PEAK) * (float) Math.PI, drift = Math.abs((float) Math.sin(2 * f5));
		float per = 0.5f / ((10 - 9 * (float) Math.sin(f5)) * (float) Math.tan(Math.toRadians(35)));
		var win = Minecraft.getInstance().getWindow();
		float aspect = win.getWidth() / (float) Math.max(1, win.getHeight());
		float midX = DOUBLE_SIZE * (offX * 0.3f * aspect * drift * per - 0.015f), apart = GAP * (DOUBLE_SIZE + .08f) * per;
		headX[0] = midX - apart;
		headX[1] = midX + apart;
		headY = DOUBLE_SIZE * (0.015f - offY * 0.3f * drift * per);
		headSize = 0.30f * DOUBLE_SIZE;
		bits = null;
		shatterAt = System.nanoTime();
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1.0f, 1.0f));
	}

	static boolean nextLoot;
	private static boolean loot;
	private static final int LOOT_N = 52;
	private static final Identifier[] TRIAL = new Identifier[5];
	static {
		for (int i = 0; i < 5; i++) TRIAL[i] = Identifier.withDefaultNamespace("textures/particle/trial_spawner_detection_" + i + ".png");
	}

	private static float rnd(double i) {
		double x = Math.sin(i * 127.1 + 311.7) * 43758.5453;
		return (float) (x - Math.floor(x));
	}

	private static void lootBurst(GuiGraphicsExtractor g, DeltaTracker delta) {
		if (!loot) return;
		var player = Minecraft.getInstance().player;
		if (player == null) return;
		var act = player.itemActivation();
		if (!act.isActive()) {
			loot = false;
			return;
		}
		float e = 40 - act.ticks() + delta.getGameTimeDeltaPartialTick(true);
		float t = (e - 8) / 20f;
		if (t < 0 || t > 1.1f) return;
		float f5 = curve(e / 40f) * (float) Math.PI, drift = Math.abs((float) Math.sin(2 * f5));
		float depth = 10 - 9 * (float) Math.sin(f5), per = 0.5f / (depth * (float) Math.tan(Math.toRadians(35)));
		var win = Minecraft.getInstance().getWindow();
		float aspect = win.getWidth() / (float) Math.max(1, win.getHeight());
		float h = g.guiHeight(), edge = 0.30f * h / depth;
		float cx = g.guiWidth() / 2f + (act.offX() * 0.3f * aspect * drift * per - 0.015f) * h;
		float cy = (0.515f - act.offY() * 0.3f * drift * per) * h;
		Matrix3x2fStack pose = g.pose();
		for (int i = 0; i < LOOT_N; i++) {
			float life = 0.7f + rnd(i + 80) * 0.4f, k = t / life;
			if (k > 1) continue;
			double ang = rnd(i + 3) * Math.PI * 2;
			float sp = 0.55f + rnd(i + 40) * 0.7f, out = 1 - (1 - k) * (1 - k) * (1 - k);
			float dist = edge * (0.35f + 1.25f * out * sp);
			float x = cx + (float) Math.cos(ang) * dist, y = cy + (float) Math.sin(ang) * dist + edge * 0.25f * k * k;
			float u = (3 + rnd(i + 7) * 1.5f) / 540f * h;
			int alpha = (int) (255 * (1 - k * k * 0.6f));
			pose.pushMatrix();
			pose.translate(x, y);
			pose.scale(u, u);
			g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, TRIAL[Math.min(4, (int) (k * 5))], -4, -4, 0, 0, 8, 8, 8, 8, 8, 8, alpha << 24 | 0xFFFFFF);
			pose.popMatrix();
		}
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		long at = shatterAt;
		if (at == 0) return;
		double t = (System.nanoTime() - at) / 1e9;
		if (t > BlockBreak.LIFE) return;
		float h = g.guiHeight(), size = headSize * h;
		if (bits == null) {
			java.util.List<BlockBreak.Bit> made = new java.util.ArrayList<>();
			java.util.Random r = new java.util.Random();
			for (float x : headX) {
				float cx = g.guiWidth() / 2f + x * h, cy = (0.5f + headY) * h;
				BlockBreak.burst(made, cx - size / 2, cy - size / 2, size, size, size, false, r);
			}
			bits = made;
		}
		BlockBreak.draw(g, bits, t * 20, face, dye == null ? 0xFFFFFF : DyeDropAnimation.hexOf(dye), 0);
	}}
