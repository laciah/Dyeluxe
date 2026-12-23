package com.dyeluxe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;

import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TotemDice {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	public enum Mode { NONE, DOUBLED, DELETED, SMALL }

	private static Mode next = Mode.NONE;
	private static Mode mode = Mode.NONE;
	private static String dye;
	private static String lastPop;

	public static final float GAP = 0.32f;
	public static final float DOUBLE_SIZE = 0.75f;
	static final float HEAD_SIZE = 0.75f, ITEM_SIZE = 0.9f;
	private static final float FLAT_SIZE = 0.68f, THIN = 0.1f;
	static final float SLOT = 0.42f;
	static final int MAX_ROW = 5;
	static final float NAME_IN = 0.18f, NAME_OUT = 0.84f;
	static final float PAIR = 0.38f;

	public record Spot(ItemStack stack, float at, boolean deleted) {}

	private static List<Spot> row = List.of();
	private static float rowWide = SLOT;
	private static float reach;

	public static float smallSize(ItemStackRenderState item, ItemStack stack) {
		var box = item.getModelBoundingBox();
		return (stack.is(Items.PLAYER_HEAD) ? HEAD_SIZE : ITEM_SIZE) * fit(Math.max(box.getXsize(), box.getYsize()));
	}

	public static float fit(double widest) {
		return widest <= FLAT_SIZE ? 1 : (float) (FLAT_SIZE / widest);
	}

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
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("dyeluxe", "slayer_break"), TotemDice::crumble);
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
		client.player.displayItemActivation(stack);
		dye = dyeName;
		shotDye = dyeName;
		lastPop = mode == Mode.NONE ? dyeName : null;
	}

	static float width(boolean two) {
		return two ? SLOT + PAIR : SLOT;
	}

	static float width(List<Boolean> two) {
		float wide = 0;
		for (boolean pair : two) wide += width(pair);
		return wide;
	}

	static float[] middles(List<Boolean> two) {
		float[] at = new float[two.size()];
		float left = -width(two) / 2;
		for (int i = 0; i < at.length; i++) {
			float wide = width(two.get(i));
			at[i] = left + wide / 2;
			left += wide;
		}
		return at;
	}

	static void place(List<ItemStack> stacks, List<Mode> fates) {
		List<Boolean> two = fates.stream().map(fate -> fate == Mode.DOUBLED).toList();
		float[] middle = middles(two);
		List<Spot> spots = new ArrayList<>();
		for (int i = 0; i < middle.length; i++) {
			if (two.get(i)) {
				spots.add(new Spot(stacks.get(i), middle[i] - PAIR / 2, false));
				spots.add(new Spot(stacks.get(i), middle[i] + PAIR / 2, false));
			} else spots.add(new Spot(stacks.get(i), middle[i], fates.get(i) == Mode.DELETED));
		}
		row = spots;
		rowWide = width(two);
	}

	static void playSmall(Minecraft client, List<ItemStack> stacks, List<Mode> fates) {
		place(stacks, fates);
		next = Mode.SMALL;
		client.player.displayItemActivation(stacks.get(0));
		reach = 0;
		float rise = client.player.itemActivation().offY();
		for (ItemStack stack : stacks) {
			ItemStackRenderState item = new ItemStackRenderState();
			client.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.FIXED, client.level, null, 0);
			reach = Math.max(reach, highest(outline(item), rise) * smallSize(item, stack));
		}
	}

	private static Set<Vector3f> outline(ItemStackRenderState item) {
		Set<Vector3f> points = new HashSet<>();
		var box = item.getModelBoundingBox();
		var skin = box.getZsize() > THIN ? null : item.pickParticleMaterial(RandomSource.create());
		if (skin != null) {
			SpriteContents art = skin.sprite().contents();
			points.addAll(tops((float) box.minX, (float) box.maxX, (float) box.minY, (float) box.maxY, art.width(), art.height(),
					(x, y) -> art.getUniqueFrames().intStream().anyMatch(frame -> !art.isTransparent(frame, x, y))));
		}
		if (points.isEmpty()) item.visitExtents(p -> points.add(new Vector3f(p)));
		return points;
	}

	static Set<Vector3f> tops(float minX, float maxX, float minY, float maxY, int w, int h, BiPredicate<Integer, Integer> solid) {
		Set<Vector3f> points = new HashSet<>();
		for (int x = 0; x < w; x++) {
			int y = 0;
			while (y < h && !solid.test(x, y)) y++;
			if (y == h) continue;
			float top = maxY - (maxY - minY) * y / h;
			for (int side = 0; side <= 1; side++) {
				float across = (maxX - minX) * (x + side) / w;
				points.add(new Vector3f(minX + across, top, 0));
				points.add(new Vector3f(maxX - across, top, 0));
			}
		}
		return points;
	}

	static float highest(Iterable<Vector3f> points, float rise) {
		float top = 0;
		Vector3f p = new Vector3f();
		for (float f = NAME_IN; f <= NAME_OUT; f += 0.02f) {
			float f5 = curve(f) * (float) Math.PI, sin = (float) Math.sin(f5), tilt = (float) Math.toRadians(6 * Math.cos(f * 8));
			Matrix4f turn = new Matrix4f().translate(0, rise * 0.3f * (float) Math.abs(Math.sin(2 * f5)), 9 * sin - 10).scale(0.8f).rotateY((float) Math.toRadians(900 * Math.abs(sin))).rotateX(tilt).rotateZ(tilt);
			for (Vector3f point : points) {
				turn.transformPosition(point, p);
				if (p.z < -0.05f) top = Math.max(top, p.y / (-2 * p.z * (float) Math.tan(Math.toRadians(35))));
			}
		}
		return top;
	}

	static boolean smallCanChange() {
		Minecraft client = Minecraft.getInstance();
		if (mode != Mode.SMALL || client == null || client.player == null) return false;
		var act = client.player.itemActivation();
		return act.isActive() && (40 - act.ticks()) / 40f < PEAK;
	}

	static float reach() {
		return reach;
	}

	public static List<Spot> row() {
		return row;
	}

	public static float shrink(float aspect) {
		return shrink(rowWide, aspect);
	}

	static float shrink(float wide, float aspect) {
		return wide <= SLOT ? 1 : Math.min(1, 0.94f * aspect / wide);
	}

	public static float shift(float at, float shrink) {
		return at * shrink * 2 * (float) Math.tan(Math.toRadians(35));
	}

	static boolean late(String dyeName, boolean doubled) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || mode != Mode.NONE || !dyeName.equals(lastPop)) return false;
		var act = client.player.itemActivation();
		if (!act.isActive() || (40 - act.ticks()) / 40f >= PEAK) return false;
		lastPop = null;
		mode = doubled ? Mode.DOUBLED : Mode.DELETED;
		return true;
	}

	public static void onActivation() {
		mode = next;
		next = Mode.NONE;
		loot = nextLoot;
		nextLoot = false;
		lastPop = null;
		shatterAt = 0;
		brokeAt = 0;
		shotDye = null;
	}

	public static Mode mode() {
		return mode;
	}

	public static boolean pastPeak(int ticksLeft, float partial) {
		return 40 - ticksLeft + partial >= PEAK * 40;
	}

	private static volatile long shatterAt;
	private static final float[] headX = new float[2];
	private static float headY, headSize;
	private static List<BlockBreak.Bit> bits;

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

	private static volatile long brokeAt;
	private static List<ItemBreak.Bit> crumbs = List.of();

	public static void breakItems(float offX, float offY) {
		if (brokeAt != 0) return;
		brokeAt = System.nanoTime();
		crumbs = List.of();
		Minecraft client = Minecraft.getInstance();
		var win = client.getWindow();
		float aspect = win.getWidth() / (float) Math.max(1, win.getHeight()), shrink = shrink(aspect);
		float f5 = curve(PEAK) * (float) Math.PI, drift = Math.abs((float) Math.sin(2 * f5)), depth = 10 - 9 * (float) Math.sin(f5);
		float per = 0.5f / (depth * (float) Math.tan(Math.toRadians(35)));
		List<ItemBreak.Bit> made = new ArrayList<>();
		java.util.Random r = new java.util.Random();
		for (Spot spot : row) {
			if (!spot.deleted()) continue;
			try {
				ItemStackRenderState item = new ItemStackRenderState();
				client.getItemModelResolver().updateForTopItem(item, spot.stack(), ItemDisplayContext.FIXED, client.level, null, 0);
				float size = shrink * smallSize(item, spot.stack());
				ItemBreak.burst(made, spot.stack(), item, spot.at() * shrink / depth + size * offX * 0.3f * aspect * drift * per, -size * offY * 0.3f * drift * per, size * per, r);
			} catch (Exception e) {
				LOGGER.warn("[Dyeluxe] Could not break {}", spot.stack(), e);
			}
		}
		crumbs = made;
		client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK.value(), 0.8f + r.nextFloat() * 0.4f, 0.8f));
	}

	private static void crumble(GuiGraphicsExtractor g, DeltaTracker delta) {
		long at = brokeAt;
		if (at == 0) return;
		double ticks = (System.nanoTime() - at) / 5e7;
		if (ticks > ItemBreak.LIFE) return;
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(g.guiWidth() / 2f, g.guiHeight() / 2f);
		pose.scale(g.guiHeight());
		ItemBreak.draw(g, crumbs, ticks);
		pose.popMatrix();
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
			List<BlockBreak.Bit> made = new java.util.ArrayList<>();
			java.util.Random r = new java.util.Random();
			for (float x : headX) {
				float cx = g.guiWidth() / 2f + x * h, cy = (0.5f + headY) * h;
				BlockBreak.burst(made, cx - size / 2, cy - size / 2, size, size, size, false, r);
			}
			bits = made;
		}
		BlockBreak.draw(g, bits, t * 20, DyeHeads.faces(dye), dye == null ? 0xFFFFFF : DyeDropAnimation.hexOf(dye), 0);
	}
}
