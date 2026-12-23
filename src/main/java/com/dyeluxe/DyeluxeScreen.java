package com.dyeluxe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.joml.Vector2f;

import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

final class DyeluxeScreen extends Screen {
	private static final int WIN_W = 420, WIN_H = 260;
	private static final double MIN_ROOM = 4 / 3.0, MAX_FILL_W = .7, MAX_FILL_H = .8;

	private static final int C_OUTER = 0xFF000000, C_BORDER = 0xFF2A2D32, C_BG = 0xFF0E0F11;
	private static final int C_TAB_TEXT = 0xFF8A8D95, C_TAB_TEXT_HOVER = 0xFFC9CBD1, C_TAB_TEXT_SEL = 0xFFE8E8EA, C_TAB_HOVER = 0xFF141518, C_TAB_SEL = 0xFF1C1E22;
	private static final int C_HDR = 0xFF0A0B0C, C_RAIL_EDGE = 0xFF1F2125, C_RAIL_SPLIT = 0xFF26282C, C_ICON_DIM = 0xFF808080;
	private static final int C_SEARCH_BG = 0xFF0B0C0E, C_SEARCH_LINE = 0xFF34373D, C_SEARCH_HOVER = 0xFF4A4E57, C_SEARCH_FOCUS = 0xFF5A5E67;
	private static final int C_SEARCH_HINT = 0xFF5D6068, C_TYPED = 0xFFE8E8EA, C_CARET = 0xFFB5B7BD, C_COUNT = 0xFF6F727A;
	private static final int C_SEC_LINE = 0xFF3A3D44, C_NAME = 0xFFE8E8EA;
	private static final int C_SW_OFF = 0xFF2A2D33, C_KNOB_OFF = 0xFF8A8D95, C_KNOB_ON = 0xFFF2F2F4;
	private static final int C_PILL = 0xFF1C1E22, C_PILL_HOVER = 0xFF24272C, C_ARROW = 0xFF8A8D95, C_ARROW_HOVER = 0xFFE8E8EA;
	private static final int C_PANEL = 0xFF15171A, C_PANEL_LINE = 0xFF3A3E46, C_ROW_HOVER = 0xFF1F2227, C_ROW_TEXT = 0xFFB5B7BD;
	private static final int C_PSEARCH_BG = 0xFF0E0F11, C_PSEARCH_LINE = 0xFF26282C, C_SEP = 0xFF23262B;
	private static final int C_TILE = 0xFF141518, C_TILE_EDGE = 0xFF24272C;
	private static final int C_SCROLL = 0xFF3A3D44, C_CHIP_EDGE = 0x33FFFFFF;

	private static final Set<String> NOT_ACCENTS = Set.of(
			"Aurora Dye", "Beach Dye", "Black Ice Dye", "Black Opal Dye", "Charcoal Dye", "Dusk Dye", "Forest Dye",
			"Frog Dye", "Hellebore Dye", "Jerry Dye", "Kingfisher Dye", "Lava Dye", "Lucky Dye", "Marine Dye",
			"Oasis Dye", "Ocean Dye", "Pastel Sky Dye", "Portal Dye", "Red Tulip Dye", "Rose Dye", "Sludge Dye",
			"Snowflake Dye", "Spirit Dye", "Spooky Dye", "Sunflower Dye", "Sunset Dye", "Twilight Dye", "Warden Dye");

	private static final int TAB_COMPENDIUM = 0, TAB_VISUALS = 1, TAB_SLAYERS = 2, TAB_DUNGEONS = 3, TAB_EXTRAS = 4, TAB_SETTINGS = 5, TABS = 6;
	private static final int HH = 30, SW = 105, RH = 24;
	private static final Identifier BOOK = Identifier.fromNamespaceAndPath("minecraft", "textures/item/book.png");
	private static final Identifier STAR = Identifier.fromNamespaceAndPath("minecraft", "textures/item/nether_star.png");
	private static final Identifier TORCH = Identifier.fromNamespaceAndPath("minecraft", "textures/block/redstone_torch.png");
	private static final Identifier ROCKET = Identifier.fromNamespaceAndPath("minecraft", "textures/item/firework_rocket.png");
	private static final Identifier SWORD = Identifier.fromNamespaceAndPath("minecraft", "textures/item/iron_sword.png");
	private static final Identifier BOW = Identifier.fromNamespaceAndPath("minecraft", "textures/item/bow.png");

	private record Entry(String name, int color) {}

	private record Choice(String name, int hex) {}

	private static boolean openNext;
	private static int savedTab = TAB_COMPENDIUM;
	private static boolean obtainedOnly;

	private final List<Choice> dyes = new ArrayList<>();
	private int dye, dye2, switchOn, titleDye;

	private final List<Entry> listed = new ArrayList<>();
	private String filteredFor;
	private List<Entry> filtered = List.of();
	private final Map<String, List<FormattedCharSequence>> lineCache = new HashMap<>();
	private int linesWidth = -1;

	private static final class Field {
		EditBox box;
		int start;
		int x1, y1, x2, y2, textX, textY, maxW;
	}

	private final Field accentField = new Field();
	private final Field[] fields = {new Field(), new Field(), new Field(), new Field(), new Field(), new Field()};
	private static final int[] pageScroll = new int[TABS];
	private static final double[] shownScroll = new double[TABS];
	private int pageMax, contY1, contY2;
	private int clearX1, clearY1, clearX2, clearY2;

	private double guiScale = 1;
	private int screenW, screenH, k = 2;
	private int px, py, pw, ph;

	private static final long SWITCH_NS = 275_000_000L, OLD_FADE_NS = 125_000_000L;
	private int tab = savedTab, prevTab = -1;
	private long switchStart;
	private double fade = 1;
	private boolean live = true;

	private final Map<String, Double> anims = new HashMap<>();
	private double dtNow;
	private long lastFrameNs;

	private double mouseRX = -1, mouseRY = -1;

	private record Hit(int x1, int y1, int x2, int y2, String key) {}

	private final List<Hit> hits = new ArrayList<>();
	private int ddX1, ddY1, ddX2, ddY2;
	private int panX1, panY1, panX2, panY2, rowsY, rowH, visibleRows;
	private boolean animOpen;
	private int anX1, anY1, anX2, anY2, apX1, apY1, apX2, apY2, apRowsY;

	private boolean open;
	private String query = "";
	private int kb = -1, scroll;
	private List<Choice> shown = new ArrayList<>();

	DyeluxeScreen() {
		super(Component.literal("Dyeluxe"));
		if (openDye == null) {
			pageScroll[TAB_COMPENDIUM] = 0;
			shownScroll[TAB_COMPENDIUM] = 0;
		}
		loadDyes();
		applyAccent();
	}

	private int builtFrom = -1;

	private void loadDyes() {
		builtFrom = NeuRepo.dyeNames().size();
		dataVer = -1;
		dyes.clear();
		listed.clear();
		for (Map.Entry<String, Integer> e : NeuRepo.hexes().entrySet()) {
			if (!NOT_ACCENTS.contains(e.getKey())) dyes.add(new Choice(e.getKey(), e.getValue()));
		}
		dyes.sort((a, b) -> a.name().compareToIgnoreCase(b.name()));
		buildList();
		filteredFor = null;
	}

	static List<String> listedNames() {
		return DyeSources.names();
	}

	private static int fontPx(double guiScale) {
		return Math.max(2, (int) Math.round(guiScale) - 1);
	}

	static void warmHeads() {
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			if (NeuRepo.dyeNames().isEmpty()) return;
			for (String n : listedNames()) {
				DyeHeads.skin(n, false);
				DyeHeads.skin(n, true);
				DyeDropAnimation.prefetch(n);
			}
		});
	}

	private void buildList() {
		for (String n : listedNames()) {
			listed.add(new Entry(n, 0xFF000000 | DyeDropAnimation.hexOf(n, 0xB5B7BD)));
		}
	}

	private void applyAccent() {
		String want = DyeluxeSettings.accentDye();
		int rgb = 0x7FFFD4;
		Choice found = null;
		for (Choice c : dyes) if (c.name().equals(want)) found = c;
		if (found == null && !dyes.isEmpty()) found = dyes.get(ThreadLocalRandom.current().nextInt(dyes.size()));
		if (found != null) rgb = found.hex();
		int[] t = tones(rgb);
		dye = t[0];
		dye2 = t[1];
		switchOn = deeper(dye2);
		titleDye = titleShade(dye);
	}

	static void openNextTick() {
		openNext = true;
	}

	static void register() {
		ClientPlayConnectionEvents.JOIN.register((h, s, client) -> warmHeads());
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!openNext) return;
			openNext = false;
			client.gui.setScreen(new DyeluxeScreen());
		});
	}

	@Override
	public void removed() {
		Minecraft.getInstance().textInputManager().stopTextInput(this);
		Auras.stopPreview();
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	static int[] tones(int rgb) {
		double r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
		return new int[] {rgbOf(r, g, b), rgbOf(r + (255 - r) * 0.35, g + (255 - g) * 0.35, b + (255 - b) * 0.35)};
	}

	private static final double KNOB_CONTRAST = 3;

	static int deeper(int argb) {
		int out = argb;
		for (int i = 1; i <= 100 && contrast(C_KNOB_ON, out) < KNOB_CONTRAST; i++) out = mix(argb, 0xFF000000, i / 100.0);
		return out;
	}

	private static final double TITLE_MIN = 5.5, TITLE_MAX = 9.5, TITLE_GAP = 1.5;

	static int titleShade(int argb) {
		double line = contrast(argb, C_BG);
		boolean darker = line >= TITLE_MIN * TITLE_GAP;
		double want = darker ? Math.min(TITLE_MAX, line / TITLE_GAP) : Math.max(TITLE_MIN, line * TITLE_GAP);
		int out = argb;
		for (int i = 1; i <= 200 && (darker ? contrast(out, C_BG) > want : contrast(out, C_BG) < want); i++) {
			out = mix(argb, darker ? 0xFF000000 : 0xFFFFFFFF, i / 200.0);
		}
		return out;
	}

	static double contrast(int a, int b) {
		double la = brightness(a), lb = brightness(b);
		return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
	}

	private static double brightness(int argb) {
		return 0.2126 * linear(argb >> 16 & 255) + 0.7152 * linear(argb >> 8 & 255) + 0.0722 * linear(argb & 255);
	}

	private static double linear(int channel) {
		double v = channel / 255.0;
		return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
	}

	private static int rgbOf(double r, double g, double b) {
		return 0xFF000000 | clamp(r) << 16 | clamp(g) << 8 | clamp(b);
	}

	private static int clamp(double v) {
		return (int) Math.round(Math.max(0, Math.min(255, v)));
	}

	private static int mix(int a, int b, double t) {
		int r = 0;
		for (int s = 0; s <= 24; s += 8) {
			int ca = a >>> s & 255, cb = b >>> s & 255;
			r |= (int) Math.round(ca + (cb - ca) * t) << s;
		}
		return r;
	}

	private static final double OPEN_LINE_START = 10, OPEN_LINE_MS = 80, OPEN_TABS = 50, OPEN_STEP = 18, OPEN_PART_MS = 130,
			OPEN_ROW_STEP = 22, OPEN_ALL_MS = 400, OPEN_FADE_MS = 80;
	private long openStart;
	private boolean opening = true;

	private double openMs() {
		return (System.nanoTime() - openStart) / 1e6;
	}

	private double openPart(double delay, double dur) {
		if (!opening) return 1;
		double q = Math.max(0, Math.min(1, (openMs() - delay) / dur));
		return 1 - Math.pow(1 - q, 3);
	}

	private double openRows() {
		return OPEN_TABS + TABS * 12 + 35;
	}

	private void rise(GuiGraphicsExtractor g, double e, Runnable part) {
		if (e >= 1) {
			part.run();
			return;
		}
		if (e <= 0.004) return;
		double was = fade;
		fade = was * e;
		g.pose().pushMatrix();
		g.pose().translate(0, Math.round(u(4) * (1 - e)));
		part.run();
		g.pose().popMatrix();
		fade = was;
	}

	private int fa(int argb) {
		if (fade >= 1) return argb;
		return (int) Math.round((argb >>> 24) * Math.max(0, fade)) << 24 | argb & 0xFFFFFF;
	}

	private static MutableComponent dyeWord() {
		return Component.literal("dye");
	}

	private static MutableComponent logoWord(String word) {
		return DyeluxeText.logo(word);
	}

	private static MutableComponent coloured(String s, int rgb) {
		return Component.literal(s).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
	}

	@Override
	protected void init() {
		Minecraft.getInstance().textInputManager().startTextInput(this);
		if (accentField.box == null) {
			for (int i = 0; i < fields.length; i++) {
				int t = i;
				fields[i].box = newBox(v -> pageScroll[t] = 0);
			}
			accentField.box = newBox(v -> {
				query = v;
				kb = 0;
				scroll = 0;
				refilter();
			});
		}
		guiScale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
		screenW = (int) Math.round(width * guiScale);
		screenH = (int) Math.round(height * guiScale);
		k = fontPx(guiScale);
		double room = Math.max(guiScale / k, MIN_ROOM);
		k = Math.max(2, Math.min(k, (int) Math.min(screenW * MAX_FILL_W / (WIN_W * MIN_ROOM), screenH * MAX_FILL_H / (WIN_H * MIN_ROOM))));
		int w = Math.min((int) Math.round(WIN_W * room), (screenW - 10) / k);
		int h = Math.min((int) Math.round(WIN_H * room), (screenH - 10) / k);
		pw = Math.max(200, w) * k + 2;
		ph = Math.max(120, h) * k + 2;
		px = Math.max(0, (screenW - pw) / 2);
		py = Math.max(0, (screenH - ph) / 2);
		lineCache.clear();
		modWarnings.clear();
		warnWidth = -1;
		linesWidth = -1;
	}

	private EditBox newBox(java.util.function.Consumer<String> onChange) {
		EditBox b = new EditBox(font, 0, 0, 200, 12, Component.empty());
		b.setMaxLength(32);
		b.setBordered(false);
		b.setFocused(false);
		b.setResponder(onChange);
		return b;
	}

	private int u(double n) {
		return (int) Math.round(n * k);
	}

	private int ox() {
		return px + 1;
	}

	private int oy() {
		return py + 1;
	}

	private int ox2() {
		return px + pw - 1;
	}

	private int oy2() {
		return py + ph - 1;
	}

	private int railTop() {
		return oy() + u(HH + 2);
	}

	private int pageL() {
		return ox() + u(SW) + u(16);
	}

	private int pageR() {
		return ox2() - u(14);
	}

	private int contentR() {
		return pageR() - u(6);
	}

	private int pageTop() {
		return railTop() + u(12);
	}

	private int tabY(int i) {
		return i == TAB_SETTINGS ? oy2() - u(6 + RH) : railTop() + u(tabAtU(railRoom(), i));
	}

	private int railRoom() {
		return (ph - 2) / k - HH - 2 - RH - 10;
	}

	private int rowU(int i) {
		return i == TAB_SETTINGS ? RH : tabRowU(railRoom());
	}

	static boolean tightRail(int room) {
		return room < 190;
	}

	static int tabRowU(int room) {
		return tightRail(room) ? Math.max(16, Math.min(RH, (room - 52) / 5)) : RH;
	}

	static int tabAtU(int room, int i) {
		int group = i / 2, row = tabRowU(room);
		if (tightRail(room)) return 4 + (group + 1) * 12 + group * 2 + i * (row + 1);
		return 6 + (group + 1) * 14 + group * 5 + i * (row + 2);
	}

	static int labelAtU(int room, int group) {
		return tabAtU(room, group * 2) - (tightRail(room) ? 10 : 12);
	}

	private int tabX1() {
		return ox() + u(5);
	}

	private int tabX2() {
		return ox() + u(SW - 5);
	}

	private static Component tabLabel(int i) {
		return Component.literal(switch (i) {
			case TAB_COMPENDIUM -> "Compendium";
			case TAB_VISUALS -> "Effects";
			case TAB_SLAYERS -> "Slayers";
			case TAB_DUNGEONS -> "Dungeons";
			case TAB_EXTRAS -> "Extras";
			default -> "Settings";
		});
	}

	private int tabAt(double mx, double my) {
		if (mx < tabX1() || mx >= tabX2()) return -1;
		for (int i = 0; i < TABS; i++) if (my >= tabY(i) && my < tabY(i) + u(rowU(i))) return i;
		return -1;
	}

	private int closeX() {
		return ox2() - u(12) - u(6);
	}

	private int closeY() {
		return oy() + u((HH - 8) / 2 - 1);
	}

	private boolean overClose() {
		return in(closeX() - u(5), oy() + u(4), closeX() + u(11), oy() + u(HH - 4));
	}

	private int textW(Component c) {
		return font.width(c) * k;
	}

	private int textW(String s) {
		return font.width(s) * k;
	}

	private void text(GuiGraphicsExtractor g, Component c, int x, int y, int color, boolean shadow) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(k, k);
		g.text(font, c, 0, 0, fa(color), shadow);
		pose.popMatrix();
	}

	private void textAt(GuiGraphicsExtractor g, Component c, int x, int y, int s, int color, boolean shadow) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(s, s);
		g.text(font, c, 0, 0, fa(color), shadow);
		pose.popMatrix();
	}

	private List<FormattedCharSequence> wrap(Component c, int w) {
		List<FormattedCharSequence> out = new ArrayList<>();
		for (FormattedCharSequence line : font.split(c, w)) out.add(out.isEmpty() ? line : noLeadingSpace(line));
		return out;
	}

	private static FormattedCharSequence noLeadingSpace(FormattedCharSequence line) {
		return sink -> {
			boolean[] lead = {true};
			return line.accept((i, style, cp) -> {
				if (lead[0] && cp == ' ') return true;
				lead[0] = false;
				return sink.accept(i, style, cp);
			});
		};
	}

	private void textAt(GuiGraphicsExtractor g, FormattedCharSequence c, int x, int y, int s, int color, boolean shadow) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(s, s);
		g.text(font, c, 0, 0, fa(color), shadow);
		pose.popMatrix();
	}

	private void text(GuiGraphicsExtractor g, FormattedCharSequence c, int x, int y, int color, boolean shadow) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(k, k);
		g.text(font, c, 0, 0, fa(color), shadow);
		pose.popMatrix();
	}

	private String fitText(String s, int maxW) {
		if (textW(s) <= maxW) return s;
		String t = s;
		while (!t.isEmpty() && textW(t + "...") > maxW) t = t.substring(0, t.length() - 1);
		return t + "...";
	}

	private static double coverage(int x, int y, double sx1, double sy1, double sx2, double sy2, double r) {
		if ((x >= sx1 + r && x + 1 <= sx2 - r) || (y >= sy1 + r && y + 1 <= sy2 - r)) return 1;
		int in = 0;
		for (int i = 0; i < 4; i++) {
			double qy = y + (i + 0.5) / 4;
			for (int j = 0; j < 4; j++) {
				double qx = x + (j + 0.5) / 4;
				if (qx < sx1 || qx >= sx2 || qy < sy1 || qy >= sy2) continue;
				double cx = qx < sx1 + r ? sx1 + r : qx > sx2 - r ? sx2 - r : qx;
				double cy = qy < sy1 + r ? sy1 + r : qy > sy2 - r ? sy2 - r : qy;
				double dx = qx - cx, dy = qy - cy;
				if (dx * dx + dy * dy <= r * r) in++;
			}
		}
		return in / 16.0;
	}

	private static final Map<Integer, Identifier> CORNERS = new HashMap<>();

	private static Identifier corner(int r) {
		return CORNERS.computeIfAbsent(r, key -> {
			int s = 2 * key;
			NativeImage img = new NativeImage(s, s, true);
			for (int y = 0; y < s; y++) {
				for (int x = 0; x < s; x++) img.setPixel(x, y, (int) Math.round(coverage(x, y, 0, 0, s, s, key) * 255) << 24 | 0xFFFFFF);
			}
			Identifier id = Identifier.fromNamespaceAndPath("dyeluxe", "menu/corner_" + key);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Dyeluxe corner " + key, img));
			return id;
		});
	}

	private static final int WIN_R = 10;

	private static final Map<Integer, Identifier> FRAME_CORNERS = new HashMap<>();

	private static double squircleDepth(double x, double y, int c) {
		double s = 2.0 * c;
		double cx = x < c ? c : x > s - c ? s - c : x;
		double cy = y < c ? c : y > s - c ? s - c : y;
		double dx = Math.abs(x - cx), dy = Math.abs(y - cy);
		if (dx == 0 || dy == 0) return Math.min(Math.min(x, s - x), Math.min(y, s - y));
		double g4 = dx * dx * dx * dx + dy * dy * dy * dy, g = Math.sqrt(Math.sqrt(g4));
		double grad = Math.sqrt(dx * dx * dx * dx * dx * dx + dy * dy * dy * dy * dy * dy) / (g * g * g);
		return (c - g) / grad;
	}

	private static Identifier frameCorner(int c, int k) {
		return FRAME_CORNERS.computeIfAbsent(c * 8 + k, key -> {
			int s = 2 * c, n = 8;
			NativeImage img = new NativeImage(s, s, true);
			for (int y = 0; y < s; y++) {
				for (int x = 0; x < s; x++) {
					int in = 0;
					for (int i = 0; i < n; i++)
						for (int j = 0; j < n; j++) if (squircleDepth(x + (j + 0.5) / n, y + (i + 0.5) / n, c) >= k) in++;
					img.setPixel(x, y, (int) Math.round(in * 255.0 / (n * n)) << 24 | 0xFFFFFF);
				}
			}
			String name = "frame_corner_" + c + "_" + k;
			Identifier id = Identifier.fromNamespaceAndPath("dyeluxe", "menu/" + name);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Dyeluxe " + name, img));
			return id;
		});
	}

	private void frameLayer(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int c, int k,
			int fx1, int fy1, int fx2, int fy2, boolean tl, boolean tr, boolean bl, boolean br, int color) {
		color = fa(color);
		Identifier id = frameCorner(c, k);
		int s = 2 * c;
		if (tl) g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y1, 0, 0, c, c, c, c, s, s, color);
		if (tr) g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y1, c, 0, c, c, c, c, s, s, color);
		if (bl) g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y2 - c, 0, c, c, c, c, c, s, s, color);
		if (br) g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y2 - c, c, c, c, c, c, c, s, s, color);
		int top = tl || tr ? y1 + c : fy1, bottom = bl || br ? y2 - c : fy2;
		if (tl || tr) g.fill(tl ? x1 + c : fx1, fy1, tr ? x2 - c : fx2, top, color);
		g.fill(fx1, Math.max(fy1, top), fx2, Math.min(fy2, bottom), color);
		if (bl || br) g.fill(bl ? x1 + c : fx1, bottom, br ? x2 - c : fx2, fy2, color);
	}

	private void fillRound(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, double r, int color) {
		int w = x2 - x1, h = y2 - y1;
		if (w <= 0 || h <= 0) return;
		color = fa(color);
		int c = (int) Math.round(Math.max(0, Math.min(r, Math.min(w, h) / 2.0)));
		if (c == 0) {
			g.fill(x1, y1, x2, y2, color);
			return;
		}
		Identifier id = corner(c);
		int s = 2 * c;
		if (w == s && h == s) {
			g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y1, 0, 0, s, s, s, s, s, s, color);
			return;
		}
		if (h == s) {
			g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y1, 0, 0, c, s, c, s, s, s, color);
			g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y1, c, 0, c, s, c, s, s, s, color);
			g.fill(x1 + c, y1, x2 - c, y2, color);
			return;
		}
		if (w == s) {
			g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y1, 0, 0, s, c, s, c, s, s, color);
			g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y2 - c, 0, c, s, c, s, c, s, s, color);
			g.fill(x1, y1 + c, x2, y2 - c, color);
			return;
		}
		g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y1, 0, 0, c, c, c, c, s, s, color);
		g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y1, c, 0, c, c, c, c, s, s, color);
		g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y2 - c, 0, c, c, c, c, c, s, s, color);
		g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y2 - c, c, c, c, c, c, c, s, s, color);
		if (w > s) {
			g.fill(x1 + c, y1, x2 - c, y1 + c, color);
			g.fill(x1 + c, y2 - c, x2 - c, y2, color);
		}
		if (h > s) g.fill(x1, y1 + c, x2, y2 - c, color);
	}

	private void fillCorners(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, double r, boolean tl, boolean tr, boolean bl, boolean br, int color) {
		int w = x2 - x1, h = y2 - y1;
		if (w <= 0 || h <= 0) return;
		color = fa(color);
		int c = (int) Math.round(Math.max(0, Math.min(r, Math.min(w, h) / 2.0)));
		if (c == 0) {
			g.fill(x1, y1, x2, y2, color);
			return;
		}
		Identifier id = corner(c);
		int s = 2 * c;
		if (tl) g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y1, 0, 0, c, c, c, c, s, s, color);
		if (tr) g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y1, c, 0, c, c, c, c, s, s, color);
		if (bl) g.blit(RenderPipelines.GUI_TEXTURED, id, x1, y2 - c, 0, c, c, c, c, c, s, s, color);
		if (br) g.blit(RenderPipelines.GUI_TEXTURED, id, x2 - c, y2 - c, c, c, c, c, c, c, s, s, color);
		g.fill(x1 + (tl ? c : 0), y1, x2 - (tr ? c : 0), y1 + c, color);
		g.fill(x1, y1 + c, x2, y2 - c, color);
		g.fill(x1 + (bl ? c : 0), y2 - c, x2 - (br ? c : 0), y2, color);
	}

	private void frame(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, double r, int edge, int fill) {
		fillRound(g, x1, y1, x2, y2, r, edge);
		fillRound(g, x1 + 1, y1 + 1, x2 - 1, y2 - 1, Math.max(0, r - 1), fill);
	}

	private void fill(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
		g.fill(x1, y1, x2, y2, fa(color));
	}

	private void arrow(GuiGraphicsExtractor g, int x, int y, boolean up, int color) {
		for (int r = 0; r < 4; r++) {
			int row = up ? 3 - r : r;
			fill(g, x + u(r), y + u(row), x + u(7 - r), y + u(row + 1), color);
		}
	}

	private void tick(GuiGraphicsExtractor g, int x, int y, int color) {
		int[][] px5 = {{6, 0}, {5, 1}, {0, 2}, {4, 2}, {1, 3}, {3, 3}, {2, 4}};
		for (int[] p : px5) fill(g, x + u(p[0]), y + u(p[1]), x + u(p[0] + 1), y + u(p[1] + 1), color);
	}

	private ScreenRectangle clipArea;

	private void clip(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
		int s = Math.max(1, (int) Math.round(guiScale));
		int gx = Math.floorDiv(x1, s), gy = Math.floorDiv(y1, s);
		clipArea = new ScreenRectangle(gx, gy, -Math.floorDiv(-x2, s) - gx, -Math.floorDiv(-y2, s) - gy);
		g.enableScissor(Math.floorDiv(x1, s) * s, Math.floorDiv(y1, s) * s, -Math.floorDiv(-x2, s) * s, -Math.floorDiv(-y2, s) * s);
	}

	private boolean in(int x1, int y1, int x2, int y2) {
		return mouseRX >= x1 && mouseRX < x2 && mouseRY >= y1 && mouseRY < y2;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		if (mouseRX < 0) {
			mouseRX = mouseX * guiScale;
			mouseRY = mouseY * guiScale;
		}
		var pose = g.pose();
		pose.pushMatrix();
		float inv = (float) (1 / guiScale);
		pose.scale(inv, inv);

		long now = System.nanoTime();
		dtNow = lastFrameNs == 0 ? 0 : Math.min(0.1, (now - lastFrameNs) / 1e9);
		lastFrameNs = now;
		if (openStart == 0) openStart = now;
		if (opening && openMs() > OPEN_ALL_MS) opening = false;
		if (NeuRepo.dyeNames().size() != builtFrom) {
			boolean had = !dyes.isEmpty();
			loadDyes();
			if (!had) applyAccent();
		}

		fade = opening ? Math.min(1, openMs() / OPEN_FADE_MS) : 1;
		int wx1 = px - 1, wy1 = py - 1, wx2 = px + pw + 1, wy2 = py + ph + 1, wc = u(WIN_R) + 1;
		frameLayer(g, wx1, wy1, wx2, wy2, wc, 0, wx1, wy1, wx2, wy2, true, true, true, true, C_OUTER);
		frameLayer(g, wx1, wy1, wx2, wy2, wc, 1, px, py, px + pw, py + ph, true, true, true, true, C_BORDER);
		frameLayer(g, wx1, wy1, wx2, wy2, wc, 2, ox(), oy(), ox2(), oy2(), true, true, true, true, C_BG);
		frameLayer(g, wx1, wy1, wx2, wy2, wc, 2, ox(), oy(), ox2(), oy() + u(HH), true, true, false, false, C_HDR);
		frameLayer(g, wx1, wy1, wx2, wy2, wc, 2, ox(), railTop(), ox() + u(SW), oy2(), false, false, true, false, C_HDR);
		fill(g, ox() + u(SW), railTop(), ox() + u(SW) + 1, oy2(), C_RAIL_EDGE);
		fade = 1;
		drawAccentLine(g);

		rise(g, openPart(OPEN_TABS, OPEN_PART_MS), () -> textAt(g, logoWord("DYELUXE"), ox() + u(12), oy() + (u(HH) - 8 * (k + 1)) / 2, k + 1, 0xFFFFFFFF, true));
		drawTabs(g);
		rise(g, openPart(OPEN_TABS + TABS * OPEN_STEP, OPEN_PART_MS), () -> {
			if (onDyePage() || comingSoon(tab)) hideSearch();
			else drawSearch(g, ox2() - u(30) - u(120), oy() + (u(HH) - u(16) - 2) / 2);
			boolean over = !open && !animOpen && overClose();
			text(g, Component.literal("x"), closeX(), closeY(), over ? C_TAB_TEXT_SEL : C_TAB_TEXT, true);
		});

		long t = prevTab < 0 ? Long.MAX_VALUE : now - switchStart;
		if (t < OLD_FADE_NS) drawPage(g, prevTab, 1 - t / (double) OLD_FADE_NS, 0, false);
		double q = Math.max(0, Math.min(1, (t / (double) SWITCH_NS - 0.3) / 0.7));
		double e = 1 - Math.pow(1 - q, 3);
		drawPage(g, tab, e, (int) Math.round(u(6) * (1 - e)), true);
		if (t >= SWITCH_NS) prevTab = -1;

		if (animOpen) drawAnimPanel(g);
		if (open) drawPanel(g);
		if (tab == TAB_COMPENDIUM && prevTab < 0 && pageStart == 0 && !opening && !open && !animOpen && hovered != null) {
			g.nextStratum();
			drawTooltip(g);
		}
		drawHint(g, tab != TAB_COMPENDIUM && prevTab < 0 && !opening && !open && !animOpen);
		pose.popMatrix();
	}

	private void drawAccentLine(GuiGraphicsExtractor g) {
		int x1 = ox(), y1 = oy() + u(HH), x2 = ox2(), y2 = y1 + u(2);
		if (opening) {
			double q = Math.max(0, Math.min(1, (openMs() - OPEN_LINE_START) / OPEN_LINE_MS));
			double e = q < 0.5 ? 4 * q * q * q : 1 - Math.pow(-2 * q + 2, 3) / 2;
			int half = (int) Math.round((x2 - x1) / 2.0 * e), mid = (x1 + x2) / 2;
			if (half <= 0) return;
			x1 = Math.max(x1, mid - half);
			x2 = Math.min(x2, mid + half);
		}
		g.fill(x1, y1, x2, y2, dye);
	}

	private void drawTabs(GuiGraphicsExtractor g) {
		int hover = open || animOpen ? -1 : tabAt(mouseRX, mouseRY);
		int x1 = tabX1(), x2 = tabX2();
		double[] in = new double[TABS];
		for (int i = 0; i < TABS; i++) in[i] = openPart(OPEN_TABS + i * OPEN_STEP, OPEN_PART_MS);
		for (int i = 0; i < TABS; i++) {
			int y = tabY(i), h = u(rowU(i));
			if (i != tab && i == hover) rise(g, in[i], () -> fillRound(g, x1, y, x2, y + h, u(4), C_TAB_HOVER));
		}
		int by = tabY(tab), bar = (rowU(tab) - 10) / 2, bh = u(rowU(tab));
		rise(g, in[tab], () -> {
			fillRound(g, x1, by, x2, by + bh, u(4), C_TAB_SEL);
			fillRound(g, x1 + u(3), by + u(bar), x1 + u(5), by + u(bar + 10), u(1), dye2);
		});
		railLabel(g, "Dyes", 0, in[TAB_COMPENDIUM]);
		railLabel(g, "Combat", 1, in[TAB_SLAYERS]);
		railLabel(g, "Other", 2, in[TAB_EXTRAS]);
		int sy = tabY(TAB_SETTINGS) - u(4);
		rise(g, in[TAB_SETTINGS], () -> fill(g, ox() + u(10), sy, ox() + u(SW - 10), sy + u(1), C_RAIL_SPLIT));
		for (int i = 0; i < TABS; i++) {
			int j = i, y = tabY(i), row = rowU(i);
			boolean lit = i == tab || i == hover;
			rise(g, in[i], () -> {
				icon(g, j, x1 + u(8), y + u((row - 16) / 2), lit);
				text(g, tabLabel(j), x1 + u(8 + 16 + 6), y + u((row - 8) / 2), j == tab ? C_TAB_TEXT_SEL : lit ? C_TAB_TEXT_HOVER : C_TAB_TEXT, true);
				if (warnKey(j) != null && isOn(warnKey(j))) text(g, Component.literal("!"), x2 - u(8) - textW("!"), y + u((row - 8) / 2), C_WARN_BAR, true);
			});
		}
	}

	private void railLabel(GuiGraphicsExtractor g, String name, int group, double e) {
		rise(g, e, () -> text(g, Component.literal(name), tabX1() + u(6), railTop() + u(labelAtU(railRoom(), group)), C_COUNT, true));
	}

	private final Map<Identifier, double[]> nudges = new HashMap<>();

	private static double middle(double[] light, double total) {
		int a = 0, b = light.length - 1;
		double skip = total * .03, first = light[a], last = light[b];
		while (first <= skip) first += light[++a];
		while (last <= skip) last += light[--b];
		return (a + b + 1) * 8.0 / light.length;
	}

	private double[] nudge(Identifier id) {
		return nudges.computeIfAbsent(id, key -> {
			try {
				var res = Minecraft.getInstance().getResourceManager().getResource(key);
				if (res.isEmpty()) return new double[] {0, 0};
				try (java.io.InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
					int w = img.getWidth(), h = Math.min(img.getHeight(), w);
					double[] light = new double[w * h];
					double max = 0;
					for (int i = 0; i < light.length; i++) {
						int c = img.getPixel(i % w, i / w);
						light[i] = Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255)) * (c >>> 24);
						max = Math.max(max, light[i]);
					}
					if (max == 0) return new double[] {0, 0};
					double[] cols = new double[w], rows = new double[h];
					double total = 0;
					for (int i = 0; i < light.length; i++) {
						if (light[i] <= max * .35) continue;
						cols[i % w] += light[i];
						rows[i / w] += light[i];
						total += light[i];
					}
					return new double[] {8 - middle(cols, total), 7.5 - middle(rows, total)};
				}
			} catch (Exception e) {
				return new double[] {0, 0};
			}
		});
	}

	private void icon(GuiGraphicsExtractor g, int i, int x, int y, boolean lit) {
		int s = u(16), color = fa(lit ? 0xFFFFFFFF : C_ICON_DIM);
		var player = Minecraft.getInstance().player;
		if (i == TAB_SETTINGS && player != null) {
			Identifier skin = player.getSkin().body().texturePath();
			int f = s * 4 / 5 / 8 * 8, o = (s - f) / 2, up = o - k / 2;
			g.blit(RenderPipelines.GUI_TEXTURED, skin, x + o, y + up, 8f, 8f, f, f, 8, 8, 64, 64, color);
			g.blit(RenderPipelines.GUI_TEXTURED, skin, x + o, y + up, 40f, 8f, f, f, 8, 8, 64, 64, color);
			return;
		}
		Identifier tex = i == TAB_COMPENDIUM ? BOOK : i == TAB_VISUALS ? STAR : i == TAB_SLAYERS ? SWORD : i == TAB_DUNGEONS ? BOW : i == TAB_EXTRAS ? ROCKET : TORCH;
		double[] n = nudge(tex);
		g.blit(RenderPipelines.GUI_TEXTURED, tex, x + u(n[0]), y + u(n[1]), 0f, 0f, s, s, 16, 16, 16, 16, color);
	}

	private void startSwitch(int to) {
		fields[tab].box.setFocused(false);
		prevTab = tab;
		leavingDye = openDye;
		if (openDye != null) {
			resetPage();
			openDye = null;
		}
		pageStart = 0;
		tab = to;
		savedTab = to;
		switchStart = System.nanoTime();
	}

	private void drawPage(GuiGraphicsExtractor g, int t, double alpha, int dy, boolean isLive) {
		if (alpha <= 0.004) {
			if (isLive) {
				hits.clear();
				ddX1 = ddY1 = ddX2 = ddY2 = 0;
				anX1 = anY1 = anX2 = anY2 = 0;
			}
			return;
		}
		int saved = tab;
		tab = t;
		fade = alpha;
		live = isLive;
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(0, dy);
		if (t == TAB_COMPENDIUM) {
			if (isLive && pageStart != 0) {
				double q = Math.min(1, (System.nanoTime() - pageStart) / (double) PAGE_NS), in = 1 - Math.pow(1 - q, 3);
				fade = alpha * in;
				pose.translate(0, Math.round(u(6) * (1 - in)));
				if (q >= 1) pageStart = 0;
			}
			Entry page = entry(isLive ? openDye : leavingDye);
			if (isLive && page == null) openDye = null;
			if (page != null) rise(g, openPart(openRows() - 20, OPEN_PART_MS), () -> drawDyePage(g, page));
			else drawDyes(g);
		} else {
			drawOptions(g);
		}
		pose.popMatrix();
		tab = saved;
		fade = 1;
		live = true;
	}

	private static MutableComponent searchHint() {
		return Component.literal("Search dyes...");
	}

	private void hideSearch() {
		Field f = fields[tab];
		f.x1 = f.y1 = f.x2 = f.y2 = 0;
		clearX1 = clearY1 = clearX2 = clearY2 = 0;
	}

	private void drawSearch(GuiGraphicsExtractor g, int x, int y) {
		Field f = fields[tab];
		Component hint = tab == TAB_COMPENDIUM ? searchHint() : Component.literal("Search options...");
		int x2 = x + u(120), y2 = y + u(16) + 2;
		boolean focused = f.box.isFocused();
		boolean over = !open && !animOpen && in(x, y, x2, y2);
		frame(g, x, y, x2, y2, u(3), focused ? C_SEARCH_FOCUS : over ? C_SEARCH_HOVER : C_SEARCH_LINE, C_SEARCH_BG);
		boolean has = !f.box.getValue().isEmpty();
		int xW = textW("x");
		f.x1 = x;
		f.y1 = y;
		f.x2 = x2;
		f.y2 = y2;
		f.textX = x + 1 + u(6);
		f.textY = y + 1 + u(4);
		f.maxW = x2 - 1 - u(6) - f.textX - (has ? xW + u(4) : 0);
		drawField(g, f, hint);
		if (has) {
			int xx = x2 - 1 - u(5) - xW;
			clearX1 = xx - u(3);
			clearY1 = y;
			clearX2 = x2;
			clearY2 = y2;
			boolean xHover = !open && !animOpen && in(clearX1, clearY1, clearX2, clearY2);
			text(g, Component.literal("x"), xx, f.textY, xHover ? C_TYPED : C_COUNT, false);
		} else {
			clearX1 = clearY1 = clearX2 = clearY2 = 0;
		}
	}

	private void drawField(GuiGraphicsExtractor g, Field f, Component hint) {
		int ty = f.textY;
		String v = f.box.getValue();
		int cur = Math.min(f.box.getCursorPosition(), v.length());
		boolean caretOn = f.box.isFocused() && (System.currentTimeMillis() / 500) % 2 == 0;
		int cw = Math.max(1, k / 2);
		if (v.isEmpty()) {
			f.start = 0;
			text(g, hint, f.textX, ty, C_SEARCH_HINT, false);
			if (caretOn) fill(g, f.textX - k, ty - k, f.textX - k + cw, ty + u(8), C_CARET);
			return;
		}
		f.start = Math.min(f.start, cur);
		while (f.start < cur && textW(v.substring(f.start, cur)) > f.maxW - k * 2) f.start++;
		int end = f.start;
		while (end < v.length() && textW(v.substring(f.start, end + 1)) <= f.maxW) end++;
		String hl = f.box.getHighlighted();
		if (!hl.isEmpty()) {
			int other = v.startsWith(hl, cur) ? cur + hl.length() : cur - hl.length();
			int a = Math.max(Math.min(cur, other), f.start), b = Math.min(Math.max(cur, other), end);
			if (b > a) fill(g, f.textX + textW(v.substring(f.start, a)), ty - k, f.textX + textW(v.substring(f.start, b)), ty + u(8), dye2 & 0xFFFFFF | 0x66000000);
		}
		text(g, Component.literal(v.substring(f.start, end)), f.textX, ty, C_TYPED, false);
		if (caretOn) {
			int cx = f.textX + textW(v.substring(f.start, cur)) - (cur == f.start ? k : 0);
			fill(g, cx, ty - k, cx + cw, ty + u(8), C_CARET);
		}
	}

	private boolean clickField(Field f, double mx, double my, boolean shift) {
		if (f.box == null) return false;
		if (mx < f.x1 || mx >= f.x2 || my < f.y1 || my >= f.y2) {
			f.box.setFocused(false);
			return false;
		}
		f.box.setFocused(true);
		String v = f.box.getValue();
		int i = f.start;
		while (i < v.length() && f.textX + textW(v.substring(f.start, i + 1)) - textW(v.substring(i, i + 1)) / 2 < mx) i++;
		f.box.moveCursorTo(i, shift);
		return true;
	}

	private void drawStrip(GuiGraphicsExtractor g) {
		int y = pageTop();
		if (tab == TAB_COMPENDIUM) {
			List<Hit> row = chips(y + u(24));
			rise(g, openPart(openRows() - 20, OPEN_PART_MS), () -> {
				drawStripParts(g, y);
				drawChips(g, row);
			});
			contY1 = row.getLast().y2() + u(10);
		} else {
			contY1 = y;
		}
		contY2 = oy2() - u(12);
	}

	private int obX1, obY1, obX2, obY2;

	private void drawStripParts(GuiGraphicsExtractor g, int y) {
		String count;
		if (!query(TAB_COMPENDIUM).isBlank() || obtainedOnly || chip != null) count = shownDyes().size() + " of " + listed.size();
		else if (DyeCollection.menuRead()) count = have() + "/" + listed.size();
		else count = String.valueOf(listed.size());
		MutableComponent title = logoWord("DYES");
		int ty = y + u(4);
		text(g, title, pageL(), ty, 0xFFFFFFFF, true);
		text(g, Component.literal(count), pageL() + textW(title) + u(4), ty, C_COUNT, true);
		Component label = Component.literal("Obtained");
		int right = contentR() - u(4);
		int sx = right - u(26), lx = sx - u(7) - textW(label);
		if (live) {
			obX1 = lx - u(3);
			obY1 = y;
			obX2 = right;
			obY2 = y + u(16);
		}
		boolean over = live && !open && !animOpen && in(obX1, obY1, obX2, obY2);
		text(g, label, lx, ty, over ? 0xFFFFFFFF : C_TAB_TEXT_SEL, true);
		toggle(g, sx, y + u(1), anim("obtained"));
	}

	private String query(int t) {
		return fields[t].box == null ? "" : fields[t].box.getValue();
	}

	private void scrollbar(GuiGraphicsExtractor g, int contentH) {
		if (pageMax <= 0) return;
		int trackH = contY2 - contY1, w = u(2);
		int thumbH = Math.max(u(12), trackH * trackH / contentH);
		int thumbY = contY1 + (int) Math.round((trackH - thumbH) * Math.min(1, shownScroll[tab] / pageMax));
		fillRound(g, pageR() - w, thumbY, pageR(), thumbY + thumbH, u(1), C_SCROLL);
	}

	private int scrollFor(int contentH) {
		int max = Math.max(0, contentH - (contY2 - contY1));
		pageScroll[tab] = Math.max(0, Math.min(pageScroll[tab], max));
		double s = Math.max(0, Math.min(shownScroll[tab], max));
		if (live) {
			pageMax = max;
			s += (pageScroll[tab] - s) * (1 - Math.exp(-dtNow * 16));
			if (Math.abs(pageScroll[tab] - s) < 0.5) s = pageScroll[tab];
		}
		shownScroll[tab] = s;
		return (int) Math.round(s);
	}

	enum Kind { SWITCH, ANIMATION, ACCENT }

	record Opt(String key, String name, Kind kind, Component hint) {}

	record Group(String title, int col, List<Opt> opts) {}

	private static Component animHint(DyeluxeSettings.Animation a) {
		return switch (a) {
			case TOTEM -> Component.literal("Pops the totem of undying animation for the ").append(dyeWord()).append(" on screen.");
			case PIRATE -> Component.literal("Yes, the pirate token animation plays for the ").append(dyeWord()).append(".");
			case NONE -> Component.literal("No animation gets played on ").append(dyeWord()).append(" drop.");
		};
	}

	private static Component boughtHint() {
		return Component.literal("Animates purchases of the ")
				.append(coloured("Pure Black", DyeluxeText.textColor(0x000000))).append(", ")
				.append(coloured("Pure White", 0xFFFFFF)).append(", ")
				.append(coloured("Bingo Blue", 0x002FA7)).append(", ")
				.append(coloured("Chocolate", 0x7B3F00)).append(" and ")
				.append(Component.literal("Dark Purple").withStyle(DyePurchase.dyeColor("Dark Purple Dye"))).append(" dyes.");
	}

	private static boolean comingSoon(int t) {
		return t == TAB_DUNGEONS;
	}

	private List<Group> groups(int t) {
		List<Group> all = new ArrayList<>();
		if (t == TAB_VISUALS) {
			List<Opt> anim = new ArrayList<>();
			anim.add(new Opt("anim", "Drop Animation", Kind.ANIMATION, animHint(DyeluxeSettings.animation())));
			if (DyeluxeSettings.animation() == DyeluxeSettings.Animation.PIRATE) {
				anim.add(new Opt("hide", "Hide Drop Message", Kind.SWITCH, Component.literal("Holds your ").append(dyeWord())
						.append(" drop message until the pirate token shows the ").append(dyeWord()).append(", then puts it in chat.")));
			}
			if (DyeluxeSettings.animation() != DyeluxeSettings.Animation.NONE) {
				anim.add(new Opt("helmet", "High Class Archfiend Helmet", Kind.SWITCH, Component.literal("Plays a special animation when your helmet doubles or deletes your ")
						.append(dyeWord()).append(" drop.")));
			}
			all.add(new Group("Animation", 0, anim));
			all.add(new Group("Aura", 0, List.of(
					new Opt("aura", "Custom Aura Particles", Kind.SWITCH,
							Component.literal("Aura particles play around you when you drop a ").append(dyeWord()).append(".")),
					new Opt("others", "Aura on Other Players", Kind.SWITCH,
							Component.literal("Plays the aura around other players when they drop a ").append(dyeWord()).append(" near you.")))));
			all.add(new Group("Purchases", 1, List.of(
					new Opt("msg", "Custom Dye Message", Kind.SWITCH, Component.literal("Puts the ").append(dyeWord())
							.append(" drop message for purchasable dyes in chat.")),
					new Opt("bought", "Animate Bought Dyes", Kind.SWITCH, boughtHint()))));
		} else if (t == TAB_SLAYERS) {
			List<Opt> drops = new ArrayList<>();
			drops.add(new Opt("slayer_drops", "Rare Drop Animation", Kind.SWITCH,
					Component.literal("Plays a small totem pop when you get a rare drop from a slayer boss.")));
			if (DyeluxeSettings.slayerDrops()) {
				drops.add(new Opt("slayer_names", "Show Item Name", Kind.SWITCH, Component.literal("Shows the drop title and the item's name above it.")));
				drops.add(new Opt("slayer_helmet", "High Class Archfiend Helmet", Kind.SWITCH,
						Component.literal("Plays a special animation when your helmet doubles or deletes a slayer drop.")));
			}
			all.add(new Group("Drops", 0, drops));
		} else if (t == TAB_EXTRAS) {
			all.add(new Group("Screenshot", 0, List.of(new Opt("shot", "Auto Screenshot", Kind.SWITCH,
					Component.literal("Takes a screenshot of your ").append(dyeWord()).append(" drop automatically.")))));
		} else {
			all.add(new Group("Menu", 0, List.of(new Opt("accent", "Accent Colour", Kind.ACCENT,
					Component.literal("Choose a ").append(dyeWord()).append(" colour for the menu's accent colour.")))));
			all.add(new Group("Servers", 1, List.of(new Opt("work_outside", "Work Outside of SkyBlock", Kind.SWITCH,
					Component.literal("Lets the features work in singleplayer and on other servers too.")))));
		}
		String q = query(t).trim().toLowerCase(Locale.ROOT);
		if (q.isEmpty()) return all;
		List<Group> out = new ArrayList<>();
		for (Group grp : all) {
			boolean title = grp.title().toLowerCase(Locale.ROOT).contains(q);
			List<Opt> keep = new ArrayList<>();
			for (Opt o : grp.opts()) {
				if (title || o.name().toLowerCase(Locale.ROOT).contains(q) || o.hint().getString().toLowerCase(Locale.ROOT).contains(q)) keep.add(o);
			}
			if (!keep.isEmpty()) out.add(new Group(grp.title(), grp.col(), keep));
		}
		return out;
	}

	private static boolean isOn(String key) {
		return switch (key) {
			case "hide" -> DyeluxeSettings.hideDropMessage();
			case "helmet" -> DyeluxeSettings.archfiendHelmet();
			case "aura" -> DyeluxeSettings.auraParticles();
			case "slayer_drops" -> DyeluxeSettings.slayerDrops();
			case "slayer_names" -> DyeluxeSettings.slayerNames();
			case "slayer_helmet" -> DyeluxeSettings.slayerHelmet();
			case "others" -> DyeluxeSettings.auraOthers();
			case "msg" -> DyeluxeSettings.purchaseMessage();
			case "bought" -> DyeluxeSettings.animateBought();
			case "work_outside" -> DyeluxeSettings.workOutside();
			case "shot" -> DyeluxeSettings.autoScreenshot();
			case "obtained" -> obtainedOnly;
			case "warn_effects" -> !DyeluxeSettings.understoodEffects();
			case "warn_slayers" -> !DyeluxeSettings.understoodSlayers();
			default -> false;
		};
	}

	private static void flip(String key) {
		switch (key) {
			case "hide" -> DyeluxeSettings.setHideDropMessage(!DyeluxeSettings.hideDropMessage());
			case "helmet" -> DyeluxeSettings.setArchfiendHelmet(!DyeluxeSettings.archfiendHelmet());
			case "slayer_drops" -> {
				DyeluxeSettings.setSlayerDrops(!DyeluxeSettings.slayerDrops());
				if (DyeluxeSettings.slayerDrops()) SlayerDrops.warmHeads();
			}
			case "slayer_names" -> DyeluxeSettings.setSlayerNames(!DyeluxeSettings.slayerNames());
			case "slayer_helmet" -> DyeluxeSettings.setSlayerHelmet(!DyeluxeSettings.slayerHelmet());
			case "aura" -> DyeluxeSettings.setAuraParticles(!DyeluxeSettings.auraParticles());
			case "others" -> DyeluxeSettings.setAuraOthers(!DyeluxeSettings.auraOthers());
			case "msg" -> DyeluxeSettings.setPurchaseMessage(!DyeluxeSettings.purchaseMessage());
			case "bought" -> DyeluxeSettings.setAnimateBought(!DyeluxeSettings.animateBought());
			case "work_outside" -> DyeluxeSettings.setWorkOutside(!DyeluxeSettings.workOutside());
			case "shot" -> DyeluxeSettings.setAutoScreenshot(!DyeluxeSettings.autoScreenshot());
			case "obtained" -> obtainedOnly = !obtainedOnly;
			case "warn_effects" -> DyeluxeSettings.understandEffects();
			case "warn_slayers" -> DyeluxeSettings.understandSlayers();
			default -> { }
		}
	}

	private double anim(String key) {
		boolean on = isOn(key);
		double cur = anims.getOrDefault(key, on ? 1.0 : 0.0), target = on ? 1 : 0;
		if (live) {
			cur += (target - cur) * (1 - Math.exp(-dtNow * 14));
			if (Math.abs(target - cur) < 0.002) cur = target;
			anims.put(key, cur);
		}
		return cur;
	}

	private void toggle(GuiGraphicsExtractor g, int x, int y, double t) {
		double e = t * t * (3 - 2 * t);
		int w = u(26), h = u(14), pad = u(2), knob = u(10);
		fillRound(g, x, y, x + w, y + h, h / 2.0, mix(C_SW_OFF, switchOn, e));
		int kx = (int) Math.round(x + pad + u(12) * e);
		fillRound(g, kx, y + pad, kx + knob, y + pad + knob, knob / 2.0, mix(C_KNOB_OFF, C_KNOB_ON, e));
	}

	private String ddLabel(Opt o) {
		if (o.kind() == Kind.ANIMATION) return DyeluxeSettings.animation().label;
		Choice cur = current();
		return cur.name() == null ? "Random" : PiratePopup.shortName(cur.name());
	}

	private static final int ACCENT_W = 104;

	private int pillW(Opt o) {
		if (o.kind() == Kind.ACCENT) return u(ACCENT_W) + 2;
		return Math.max(u(96), u(10) + textW(ddLabel(o)) + u(6 + 7 + 2 + 7)) + 2;
	}

	private static final int OPT_ROW = 26, OPT_TITLE = 16, OPT_GAP = 18, OPT_PAD = 4, HINT_W = 200;

	private int groupHeight(Group grp) {
		return u(OPT_TITLE + OPT_ROW * grp.opts().size());
	}

	private int optionsWidth(List<Group> gs) {
		int w = 0;
		for (Group grp : gs) for (Opt o : grp.opts()) w = Math.max(w, textW(o.name()) + u(8) + (o.kind() == Kind.SWITCH ? u(26) : pillW(o)));
		return w;
	}

	private void drawOptions(GuiGraphicsExtractor g) {
		drawStrip(g);
		if (live) {
			hoverOpt = null;
			hits.clear();
			ddX1 = ddY1 = ddX2 = ddY2 = 0;
			anX1 = anY1 = anX2 = anY2 = 0;
		}
		int x1 = pageL(), x2 = contentR();
		if (comingSoon(tab)) {
			if (live) pageMax = 0;
			Component soon = Component.literal("Coming soon");
			rise(g, openPart(openRows(), OPEN_PART_MS), () -> text(g, soon, (ox() + u(SW) + ox2() - textW(soon)) / 2, (railTop() + oy2() - u(8)) / 2, C_COUNT, true));
			return;
		}
		int half = (x2 - x1 - u(24)) / 2;
		List<Group> gs = groups(tab);
		boolean narrow = optionsWidth(gs) > half;
		int colW = narrow ? x2 - x1 : half;
		int[] colH = new int[2];
		int[] count = new int[2];
		for (Group grp : gs) {
			int c = narrow ? 0 : grp.col();
			colH[c] += groupHeight(grp) + (count[c]++ > 0 ? u(OPT_GAP) : 0);
		}
		String wk = warnKey(tab);
		double shown = wk == null ? 0 : anim(wk);
		ModWarning mw = shown > 0 ? modWarning(wk, x2 - x1 - warnTextX() - u(9)) : null;
		int top = mw == null ? 0 : (int) Math.round((mw.height() + u(WARN_GAP)) * shown);
		int contentH = top + (gs.isEmpty() ? u(12) : Math.max(colH[0], colH[1]));
		int sc = scrollFor(contentH);

		clip(g, x1 - u(OPT_PAD), contY1, pageR(), contY2);
		if (mw != null) {
			double f = fade;
			fade = f * Math.max(0, 1 - (1 - shown) * 3);
			rise(g, openPart(openRows(), OPEN_PART_MS), () -> drawModWarning(g, wk, mw, x1, x2, contY1 - sc, isOn(wk)));
			fade = f;
		}
		int[] y = {contY1 - sc + top, contY1 - sc + top};
		if (gs.isEmpty()) text(g, Component.literal("No options match"), x1, y[0] + u(4), C_COUNT, false);
		for (Group grp : gs) {
			int c = narrow ? 0 : grp.col(), cx = c == 0 ? x1 : x2 - colW, at = y[c];
			y[c] += groupHeight(grp) + u(OPT_GAP);
			rise(g, openPart(openRows() + c * OPEN_ROW_STEP, OPEN_PART_MS + 20), () -> drawGroup(g, grp, cx, cx + colW, at));
		}
		g.disableScissor();
		rise(g, openPart(openRows(), OPEN_PART_MS), () -> scrollbar(g, contentH));
	}

	private void drawGroup(GuiGraphicsExtractor g, Group grp, int x1, int x2, int y) {
		text(g, Component.literal(grp.title()), x1, y, titleDye, true);
		y += u(OPT_TITLE);
		int left = x1 - u(OPT_PAD), right = x2 + u(OPT_PAD), rowH = u(OPT_ROW);
		boolean pageHover = !open && !animOpen && live && in(left, contY1, right, contY2);
		for (Opt o : grp.opts()) {
			int top = y + u(4);
			boolean over = pageHover && in(left, y, right, y + rowH);
			if (over) hoverOpt = o;
			double lit = glow(o.key(), over);
			if (lit > 0) fillRound(g, left, y, right, y + rowH, u(3), mix(C_BG, C_ROW_HOVER, lit));
			text(g, Component.literal(o.name()), x1, top + u(5), C_NAME, true);
			if (o.kind() == Kind.SWITCH) {
				toggle(g, x2 - u(26), top + u(2), anim(o.key()));
				if (live) hits.add(new Hit(left, y, right, y + rowH, o.key()));
			} else {
				int w = pillW(o), dx1 = x2 - w, dy1 = top + (u(18) - u(16) - 2) / 2, dy2 = dy1 + u(16) + 2;
				boolean isOpen = o.kind() == Kind.ANIMATION ? animOpen : open;
				boolean hover = pageHover && in(dx1, dy1, x2, dy2);
				pill(g, o, dx1, dy1, x2, dy2, hover, isOpen);
				if (live && o.kind() == Kind.ANIMATION) {
					anX1 = dx1;
					anY1 = dy1;
					anX2 = x2;
					anY2 = dy2;
				} else if (live) {
					ddX1 = dx1;
					ddY1 = dy1;
					ddX2 = x2;
					ddY2 = dy2;
				}
			}
			y += rowH;
		}
	}

	private Opt hoverOpt, hintOpt;
	private double hintAlpha;
	private final Map<String, Double> glows = new HashMap<>();

	private double glow(String key, boolean over) {
		double cur = glows.getOrDefault(key, 0.0);
		if (live) {
			cur += ((over ? 1 : 0) - cur) * (1 - Math.exp(-dtNow * 18));
			if (cur < 0.01) cur = 0;
			glows.put(key, cur);
		}
		return cur;
	}

	private void drawHint(GuiGraphicsExtractor g, boolean allowed) {
		Opt now = allowed ? hoverOpt : null;
		if (now != null) hintOpt = now;
		hintAlpha = allowed ? hintAlpha + ((now != null ? 1 : 0) - hintAlpha) * (1 - Math.exp(-dtNow * 18)) : 0;
		if (hintOpt == null || hintAlpha < 0.02) return;
		List<FormattedCharSequence> lines = wrap(hintOpt.hint(), HINT_W);
		int tw = 0;
		for (FormattedCharSequence l : lines) tw = Math.max(tw, font.width(l) * k);
		int w = tw + u(18) + 2, h = lines.size() * u(12) + u(12) + 2;
		int x = (int) mouseRX + u(4), y = (int) mouseRY + u(5);
		if (x + w > screenW - u(4)) x = Math.max(u(4), screenW - u(4) - w);
		if (y + h > screenH - u(4)) y = Math.max(u(4), (int) mouseRY - u(3) - h);
		g.nextStratum();
		double was = fade;
		fade = hintAlpha;
		fillRound(g, x - 1, y - 1, x + w + 1, y + h + 1, u(4) + 1, C_OUTER);
		frame(g, x, y, x + w, y + h, u(4), C_PANEL_LINE, C_PANEL);
		for (int l = 0; l < lines.size(); l++) text(g, lines.get(l), x + 1 + u(9), y + 1 + u(8) + l * u(12), C_ROW_TEXT, true);
		fade = was;
	}

	private void pill(GuiGraphicsExtractor g, Opt o, int x1, int y1, int x2, int y2, boolean hover, boolean isOpen) {
		fillRound(g, x1, y1, x2, y2, (y2 - y1) / 2.0, hover || isOpen ? C_PILL_HOVER : C_PILL);
		int tx = x1 + 1 + u(10), ty = y1 + 1 + u(4);
		if (o.kind() == Kind.ACCENT && current().name() != null) {
			chip(g, tx, ty, current().hex());
			tx += u(14);
		}
		String label = ddLabel(o);
		if (o.kind() == Kind.ACCENT) label = fitText(label, x2 - 1 - u(6 + 7 + 2 + 7) - tx);
		text(g, Component.literal(label), tx, ty, C_NAME, true);
		arrow(g, x2 - 1 - u(7 + 2 + 7), y1 + 1 + u(6), isOpen, hover || isOpen ? C_ARROW_HOVER : C_ARROW);
	}

	private void chip(GuiGraphicsExtractor g, int x, int y, int rgb) {
		frame(g, x, y, x + u(8), y + u(8), u(1), C_CHIP_EDGE, 0xFF000000 | rgb);
	}

	private void drawAnimPanel(GuiGraphicsExtractor g) {
		DyeluxeSettings.Animation[] all = DyeluxeSettings.Animation.values();
		int pad = u(3), rh = u(14);
		apX1 = anX1;
		apX2 = anX2;
		apY1 = anY2 + u(2);
		apRowsY = apY1 + 1 + pad;
		apY2 = apRowsY + all.length * rh + pad + 1;
		frame(g, apX1, apY1, apX2, apY2, u(3), C_PANEL_LINE, C_PANEL);
		int rx1 = apX1 + 1 + pad, rx2 = apX2 - 1 - pad;
		int hover = in(rx1, apRowsY, rx2, apRowsY + all.length * rh) ? (int) ((mouseRY - apRowsY) / rh) : -1;
		for (int i = 0; i < all.length; i++) {
			int y = apRowsY + i * rh;
			if (i == hover) fillRound(g, rx1, y, rx2, y + rh, u(2), C_ROW_HOVER);
			boolean sel = all[i] == DyeluxeSettings.animation();
			text(g, Component.literal(all[i].label), rx1 + u(5), y + u(3), sel ? dye2 : i == hover ? 0xFFFFFFFF : C_ROW_TEXT, false);
		}
	}

	private void pickAnimation(DyeluxeSettings.Animation a) {
		DyeluxeSettings.setAnimation(a);
		animOpen = false;
		if (a == DyeluxeSettings.Animation.PIRATE) PiratePopup.preload();
	}

	private static MutableComponent noMatch() {
		return Component.literal("No ").append(dyeWord()).append(" matches");
	}

	private List<Entry> filteredList() {
		String dq = query(TAB_COMPENDIUM);
		if (dq.equals(filteredFor)) return filtered;
		filteredFor = dq;
		String q = dq.trim().toLowerCase(Locale.ROOT);
		if (q.isEmpty()) return filtered = listed;
		List<Entry> out = new ArrayList<>();
		for (Entry e : listed) if (PiratePopup.shortName(e.name()).toLowerCase(Locale.ROOT).contains(q)) out.add(e);
		return filtered = out;
	}

	private List<FormattedCharSequence> nameLines(String name, int maxFontW) {
		if (maxFontW != linesWidth) {
			lineCache.clear();
			linesWidth = maxFontW;
		}
		return lineCache.computeIfAbsent(name, n -> wrap(Component.literal(PiratePopup.shortName(n)), maxFontW));
	}

	private static final int COLS = 4, TILE_GAP = 8, HEAD = 46, ART = 60, FOOT = 18;
	private static final int C_HEAD_GONE = 0xFF595959, C_STRIP = 0xFF0F1012, C_STRIP_LINE = 0xFF24272C, C_LINE_GONE = 0xFF2A2D32;
	private static final int C_NUM = 0xFFE8E8EA, C_NUM_GONE = 0xFF4A4D55, C_ART_HOVER = 0x12FFFFFF;
	private static final int C_WARN_BG = 0xFF17150B, C_WARN_EDGE = 0xFF4A4118, C_WARN_BAR = 0xFFFFDE2F, C_WARN_CMD = 0xFFFFFF55, C_WARN_BTN = 0xFF3A3313, C_WARN_BTN_HOVER = 0xFF50461A;

	private Entry hovered;

	private int dataVer = -1;
	private final Map<String, Integer> gotCache = new HashMap<>();
	private int haveCache, mostCache;
	private List<Entry> shownCache, shownFrom;
	private int shownVer = -1;
	private boolean shownObtained;
	private String shownChip;

	private void syncData() {
		int v = DyeCollection.version();
		if (v == dataVer) return;
		dataVer = v;
		gotCache.clear();
		haveCache = 0;
		mostCache = 0;
		for (Entry e : listed) {
			int n = DyeCollection.dropped(e.name());
			gotCache.put(e.name(), n);
			if (n > 0) haveCache++;
			mostCache = Math.max(mostCache, n);
		}
		tipEntry = null;
	}

	private int got(Entry e) {
		syncData();
		return gotCache.getOrDefault(e.name(), -1);
	}

	private int have() {
		syncData();
		return haveCache;
	}

	private List<Entry> shownDyes() {
		syncData();
		List<Entry> list = filteredList();
		if (!obtainedOnly && chip == null) return list;
		if (shownCache != null && shownFrom == list && shownVer == dataVer && shownObtained == obtainedOnly && Objects.equals(shownChip, chip)) return shownCache;
		List<Entry> out = new ArrayList<>();
		for (Entry e : list) if ((!obtainedOnly || got(e) > 0) && (chip == null || chip.equals(DyeSources.group(e.name())))) out.add(e);
		shownObtained = obtainedOnly;
		shownChip = chip;
		shownFrom = list;
		shownVer = dataVer;
		return shownCache = out;
	}

	private int stripLine() {
		return k + 1;
	}

	private static Component warning() {
		return Component.literal("Do ").append(coloured("/dyes", C_WARN_CMD & 0xFFFFFF))
				.append(" on SkyBlock and click the orange dye to open the dye list. Dyeluxe reads it to see which dyes you've dropped.");
	}

	private int warnTextX() {
		return u(2) + u(9) + textW("!") + u(7);
	}

	private void warnBox(GuiGraphicsExtractor g, int x1, int y, int x2, int h, List<FormattedCharSequence> lines) {
		int in = x1 + u(2);
		fillCorners(g, in, y, x2, y + h, u(3), false, true, false, true, C_WARN_EDGE);
		fillCorners(g, in, y + 1, x2 - 1, y + h - 1, u(3) - 1, false, true, false, true, C_WARN_BG);
		fill(g, x1, y, in, y + h, C_WARN_BAR);
		text(g, Component.literal("!"), in + u(9), y + u(7), C_WARN_BAR, true);
		for (int l = 0; l < lines.size(); l++) text(g, lines.get(l), x1 + warnTextX(), y + u(7) + l * u(11), C_NAME, true);
	}

	private static final String UNDERSTAND = "I understand";
	private static final int WARN_BTN_H = 16, WARN_BTN_PAD = 8, WARN_GAP = 14;

	private record ModWarning(int room, boolean under, List<FormattedCharSequence> lines, int height) {}

	private final Map<String, ModWarning> modWarnings = new HashMap<>();

	private static String warnKey(int t) {
		return t == TAB_VISUALS ? "warn_effects" : t == TAB_SLAYERS ? "warn_slayers" : null;
	}

	private int understandW() {
		return textW(UNDERSTAND) - k + 2 * u(WARN_BTN_PAD);
	}

	private List<FormattedCharSequence> modLines(String key, int room) {
		String first = "Other mods (" + ("warn_effects".equals(key) ? "Skyblocker, DyeAddons" : "Skyblocker") + ") have animations too.";
		String second = "Turn them off in those mods, or both will play at once.";
		int w = Math.max(40, room / k);
		boolean split = font.width(first) <= w && font.width(second) <= w;
		return wrap(Component.literal(first + (split ? "\n" : " ") + second), w);
	}

	private ModWarning modWarning(String key, int room) {
		ModWarning old = modWarnings.get(key);
		if (old != null && old.room() == room) return old;
		List<FormattedCharSequence> lines = modLines(key, room - understandW() - u(8));
		boolean under = lines.size() > 3;
		if (under) lines = modLines(key, room);
		int text = u(11) * lines.size() - u(3);
		int h = under ? u(7) + text + u(6 + WARN_BTN_H + 7) : u(14) + Math.max(text, u(WARN_BTN_H));
		ModWarning made = new ModWarning(room, under, lines, h);
		modWarnings.put(key, made);
		return made;
	}

	private void drawModWarning(GuiGraphicsExtractor g, String key, ModWarning w, int x1, int x2, int y, boolean ready) {
		warnBox(g, x1, y, x2, w.height(), w.lines());
		int bw = understandW(), bh = u(WARN_BTN_H);
		int bx = w.under() ? x1 + warnTextX() : x2 - u(9) - bw;
		int by = w.under() ? y + w.height() - u(7) - bh : y + (w.height() - bh) / 2;
		boolean over = ready && !open && !animOpen && live && in(x1, contY1, x2, contY2) && in(bx, by, bx + bw, by + bh);
		fillRound(g, bx, by, bx + bw, by + bh, u(3), over ? C_WARN_BTN_HOVER : C_WARN_BTN);
		text(g, Component.literal(UNDERSTAND), bx + u(WARN_BTN_PAD), by + u((WARN_BTN_H - 8) / 2), C_WARN_BAR, true);
		if (live && ready) hits.add(new Hit(bx, by, bx + bw, by + bh, key));
	}

	private int warnWidth = -1;
	private List<FormattedCharSequence> warnCache = List.of();

	private List<FormattedCharSequence> warnLines(int fontW) {
		if (fontW != warnWidth) {
			warnWidth = fontW;
			warnCache = wrap(warning(), fontW);
		}
		return warnCache;
	}

	private void drawDyes(GuiGraphicsExtractor g) {
		drawStrip(g);
		if (live) {
			hits.clear();
			hovered = null;
		}
		List<Entry> list = shownDyes();
		int x1 = pageL(), x2 = contentR();
		int gap = u(TILE_GAP), line = stripLine();
		int tw = (x2 - x1 - gap * (COLS - 1)) / COLS;
		boolean warn = !DyeCollection.menuRead();
		int wx2 = x2 - u(4), warnTextX = warnTextX();
		List<FormattedCharSequence> wl = warn ? warnLines(Math.max(40, (wx2 - x1 - warnTextX - u(9)) / k)) : List.of();
		int warnH = warn ? u(7 + 7 - 3) + wl.size() * u(11) : 0;
		int top = warn ? warnH + u(10) : 0;
		int nameW = Math.max(10, (tw - 2 - u(12) - (dataVer >= 0 && mostCache >= 0 ? textW(String.valueOf(Math.max(0, mostCache))) : 0) - u(6)) / k);
		int rows = (list.size() + COLS - 1) / COLS;
		int[] rowY = new int[rows + 1], rowLines = new int[rows];
		for (int rIdx = 0; rIdx < rows; rIdx++) {
			int most = 1;
			for (int c = 0; c < COLS && rIdx * COLS + c < list.size(); c++) most = Math.max(most, Math.min(2, nameLines(list.get(rIdx * COLS + c).name(), nameW).size()));
			rowLines[rIdx] = most;
			rowY[rIdx + 1] = rowY[rIdx] + tileH(most) + gap;
		}
		int contentH = top + (list.isEmpty() ? u(12) : rowY[rows] - gap);
		int sc = scrollFor(contentH);
		clip(g, x1 - u(2), contY1, pageR(), contY2);
		int y0 = contY1 - sc;
		if (warn) {
			int wy = y0;
			rise(g, openPart(openRows(), OPEN_PART_MS), () -> {
				warnBox(g, x1, wy, wx2, warnH, wl);
			});
		}
		if (list.isEmpty()) {
			Component none = obtainedOnly && query(TAB_COMPENDIUM).isBlank() ? Component.literal(chip == null ? "You haven't dropped any dyes yet" : "You haven't " + ("Bought".equals(chip) ? "bought" : "dropped") + " any of these yet") : noMatch();
			text(g, none, x1, y0 + top + u(4), C_COUNT, false);
			g.disableScissor();
			return;
		}
		boolean mouseIn = live && !open && !animOpen && prevTab < 0 && !opening && in(x1, contY1, x2, contY2);
		int r = u(3);
		int firstRow = 0;
		while (firstRow < rows - 1 && y0 + top + rowY[firstRow + 1] < contY1) firstRow++;
		for (int i = 0; i < list.size(); i++) {
			int rIdx = i / COLS, th = tileH(rowLines[rIdx]);
			int x = x1 + (i % COLS) * (tw + gap), y = y0 + top + rowY[rIdx];
			if (y + th < contY1 || y > contY2) continue;
			Entry e = list.get(i);
			int got = got(e);
			boolean gone = got == 0;
			int row = Math.min(4, Math.max(0, rIdx - firstRow));
			boolean over = mouseIn && in(x, y, x + tw, y + th);
			if (over) hovered = e;
			rise(g, openPart(openRows() + row * OPEN_ROW_STEP, OPEN_PART_MS + 20), () -> {
				int c = DyeluxeText.textColor(e.color()) | 0xFF000000;
				List<FormattedCharSequence> nl = nameLines(e.name(), nameW);
				int own = Math.max(1, Math.min(2, nl.size()));
				int inner = u(FOOT + 10 * (own - 1)), art = th - 2 - line - inner, fy = y + 1 + art;
				frame(g, x, y, x + tw, y + th, r, C_TILE_EDGE, C_TILE);
				if (over) fillCorners(g, x + 1, y + 1, x + tw - 1, fy, r - 1, true, true, false, false, C_ART_HOVER);
				Spin s = live ? spinning(e.name(), over) : null;
				double bob = s == null ? 0 : Math.sin(s.phase) * s.amp * u(3.27);
				head(g, e.name(), gone, x + tw / 2, y + 1 + art / 2 - bob, u(HEAD), u(ART), s == null ? 0 : s.off, clipArea);
				fillCorners(g, x + 1, fy, x + tw - 1, y + th - 1, r - 1, false, false, true, true, gone ? C_STRIP : mix(C_STRIP, c, 0.16));
				fill(g, x + 1, fy, x + tw - 1, fy + line, gone ? C_LINE_GONE : mix(C_STRIP_LINE, c, 0.60));
				int ny = fy + line + (inner - u(8 + 10 * (own - 1))) / 2;
				int nameColor = gone ? (0x73 << 24 | c & 0xFFFFFF) : c;
				for (int l = 0; l < Math.min(2, nl.size()); l++) text(g, nl.get(l), x + 1 + u(6), ny + l * u(10), nameColor, true);
				if (got >= 0) {
					Component n = Component.literal(String.valueOf(got));
					text(g, n, x + tw - 1 - u(6) - textW(n), fy + line + (inner - u(8)) / 2, gone ? C_NUM_GONE : C_NUM, true);
				}
			});
		}
		g.disableScissor();
		rise(g, openPart(openRows(), OPEN_PART_MS), () -> scrollbar(g, contentH));
	}

	private static final long PAGE_NS = 200_000_000L;
	private static final int C_RULE = 0xFF2C2F35, C_PLAY = 0xFF24272C, C_PLAY_HOVER = 0xFF30343A;
	private static final double HEAD_WIDTH = 8 * Math.sqrt(2) / 15.49, HEAD_YAW = 45, HEAD_PITCH = 35.264;

	private static String openDye;
	private static String chip;
	private String leavingDye;
	private long pageStart;

	private int bkX1, bkY1, bkX2, bkY2, plX1, plY1, plX2, plY2;
	private int dyeScroll, dyeMax;
	private double dyeShown;

	private static final class Spin {
		double off, vel, amp, phase;
	}

	private final Map<String, Spin> spins = new HashMap<>();

	private boolean onDyePage() {
		return tab == TAB_COMPENDIUM && openDye != null;
	}

	private void resetPage() {
		dyeScroll = 0;
		dyeShown = 0;
		Auras.stopPreview();
	}

	private void openDye(String name) {
		resetPage();
		fields[TAB_COMPENDIUM].box.setFocused(false);
		openDye = name;
		hovered = null;
		spins.clear();
		pageStart = System.nanoTime();
	}

	private void closeDye() {
		resetPage();
		openDye = null;
		pageStart = System.nanoTime();
	}

	private Entry entry(String name) {
		if (name == null) return null;
		for (Entry e : listed) if (e.name().equals(name)) return e;
		return null;
	}

	private void head(GuiGraphicsExtractor g, String name, boolean grey, double cx, double cy, double size, double box, double off, ScreenRectangle area) {
		Identifier skin = DyeHeads.skin(name, grey);
		if (skin == null) return;
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate((float) cx, (float) cy);
		HeadPip.draw(g, skin, (float) (size * HEAD_WIDTH), (float) box, (float) (HEAD_YAW + Math.toDegrees(off)), (float) HEAD_PITCH, 0, fade, grey ? C_HEAD_GONE & 0xFFFFFF : 0xFFFFFF, area);
		pose.popMatrix();
	}

	private Spin spinning(String name, boolean over) {
		Spin s = spins.get(name);
		if (s == null) {
			if (!over) return null;
			spins.put(name, s = new Spin());
		}
		double dt = Math.min(0.05, dtNow);
		if (over) {
			s.vel += (1 - s.vel) * (1 - Math.exp(-dt * 5));
			s.off += s.vel * dt;
			s.amp += (1 - s.amp) * (1 - Math.exp(-dt * 4));
		} else {
			double w = 2 * Math.PI, k = 7;
			s.off = ((s.off + Math.PI) % w + w) % w - Math.PI;
			double c = s.vel + k * s.off, d = Math.exp(-k * dt);
			s.off = (s.off + c * dt) * d;
			s.vel = (s.vel - k * c * dt) * d;
			s.amp += (0 - s.amp) * (1 - Math.exp(-dt * 7));
			if (Math.abs(s.off) < 0.002 && Math.abs(s.vel) < 0.02 && s.amp < 0.01) {
				spins.remove(name);
				return null;
			}
		}
		s.phase += 2 * dt;
		return s;
	}

	private List<Hit> chips(int y) {
		List<Hit> out = new ArrayList<>();
		int x = pageL(), right = contentR() - u(4);
		for (String s : DyeSources.groups()) {
			int w = textW(s) + u(14);
			if (x > pageL() && x + w > right) {
				x = pageL();
				y += u(20);
			}
			out.add(new Hit(x, y, x + w, y + u(16), s));
			x += w + u(4);
		}
		return out;
	}

	private void drawChips(GuiGraphicsExtractor g, List<Hit> all) {
		for (Hit h : all) {
			boolean on = h.key().equals(chip), over = live && !opening && in(h.x1(), h.y1(), h.x2(), h.y2());
			fillRound(g, h.x1(), h.y1(), h.x2(), h.y2(), u(4), on ? mix(C_PILL, dye, 0.26) : over ? C_PILL_HOVER : C_PILL);
			text(g, Component.literal(h.key()), h.x1() + u(7), h.y1() + u(4), on ? 0xFFFFFFFF : C_TAB_TEXT, true);
		}
	}

	private String oddsFor;
	private int oddsW = -1, oddsRoom, oddsBig, oddsScale, oddsVer = -1, oddsH;
	private final List<FormattedCharSequence> oddsLines = new ArrayList<>();
	private final List<Integer> oddsAt = new ArrayList<>();

	private void layoutOdds(String name, int w, int h) {
		int ver = DyeCollection.version();
		int big = k + 1;
		if (name.equals(oddsFor) && w == oddsW && h == oddsRoom && big == oddsBig && ver == oddsVer) return;
		oddsFor = name;
		oddsW = w;
		oddsRoom = h;
		oddsBig = big;
		oddsVer = ver;
		for (int s : big == k ? new int[] {k} : new int[] {big, k}) {
			oddsLines.clear();
			oddsAt.clear();
			oddsScale = s;
			int y = 0;
			for (DyeSources.Para p : DyeSources.page(name)) {
				if (p.gap()) y += 6 * s;
				for (FormattedCharSequence line : wrap(p.text(), Math.max(20, (w - u(4)) / s))) {
					oddsLines.add(line);
					oddsAt.add(y);
					y += 11 * s;
				}
			}
			oddsH = y;
			if (y <= h) break;
		}
	}

	private void drawDyePage(GuiGraphicsExtractor g, Entry e) {
		if (live) {
			hits.clear();
			hovered = null;
			pageMax = 0;
		}
		boolean small = pw < u(500);
		int x1 = pageL(), x2 = pageR(), y = pageTop(), bottom = oy2() - u(12);
		int c = DyeluxeText.textColor(e.color()) | 0xFF000000;
		boolean mouse = live && !opening && prevTab < 0;

		bkX1 = x1;
		bkY1 = y;
		bkX2 = x1 + u(16);
		bkY2 = y + u(16);
		boolean overBack = mouse && in(bkX1, bkY1, bkX2, bkY2);
		fillRound(g, bkX1, bkY1, bkX2, bkY2, u(4), overBack ? C_PILL_HOVER : C_PILL);
		int[] back = {3, 2, 1, 0, 0, 1, 2, 3};
		for (int i = 0; i < 8; i++) fill(g, x1 + u(6 + back[i]), y + u(4 + i), x1 + u(7 + back[i]), y + u(5 + i), overBack ? C_ARROW_HOVER : C_ARROW);
		text(g, Component.literal(PiratePopup.shortName(e.name()) + " Dye"), x1 + u(24), y + u(4), c, true);
		int got = got(e);
		if (got >= 0) {
			Component label = Component.literal(DyeSources.bought(e.name()) ? "You've bought: " : "You've dropped: "), n = Component.literal(String.valueOf(got));
			int nx = x2 - textW(n);
			text(g, n, nx, y + u(4), got > 0 ? dye2 : C_NUM, true);
			text(g, label, nx - textW(label), y + u(4), C_TAB_TEXT, true);
		}
		int rule = y + u(25);
		fill(g, x1, rule, x2, rule + 1, C_RULE);

		int top = rule + u(small ? 9 : 12), gap = u(16), lw = (int) Math.round((x2 - x1 - gap) * .56), lx2 = x1 + lw, rx1 = lx2 + gap;
		text(g, Component.literal("HOW TO GET"), x1, top, C_NAME, true);
		fill(g, x1, top + u(13), lx2, top + u(14), C_SEC_LINE);
		text(g, Component.literal("PREVIEW"), rx1, top, C_NAME, true);
		fill(g, rx1, top + u(13), x2, top + u(14), C_SEC_LINE);

		int oy = top + u(14 + (small ? 6 : 9)), oh = bottom - oy;
		layoutOdds(e.name(), lw, oh);
		if (live) {
			dyeMax = Math.max(0, oddsH - oh);
			dyeScroll = Math.max(0, Math.min(dyeScroll, dyeMax));
			dyeShown += (dyeScroll - dyeShown) * (1 - Math.exp(-dtNow * 16));
			if (Math.abs(dyeScroll - dyeShown) < 0.5) dyeShown = dyeScroll;
		}
		int off = (int) Math.round(dyeShown);
		clip(g, x1 - u(1), oy, lx2, bottom);
		for (int i = 0; i < oddsLines.size(); i++) {
			int ly = oy + oddsAt.get(i) - off;
			if (ly + 10 * oddsScale < oy || ly > bottom) continue;
			textAt(g, oddsLines.get(i), x1, ly, oddsScale, 0xFFFFFFFF, true);
		}
		g.disableScissor();
		if (dyeMax > 0) {
			int th = Math.max(u(12), oh * oh / oddsH), ty = oy + (int) Math.round((oh - th) * Math.min(1, dyeShown / dyeMax));
			fillRound(g, lx2 - u(2), ty, lx2, ty + th, u(1), C_SCROLL);
		}

		int bw = u(small ? 92 : 130), bx = rx1 + (x2 - rx1 - bw) / 2, by = bottom - u(18);
		int areaTop = top + u(14), areaH = by - areaTop;
		drawModel(g, e, rx1, x2, rule + 1, areaTop, areaH, bottom);
		plX1 = bx;
		plY1 = by;
		plX2 = bx + bw;
		plY2 = bottom;
		boolean overPlay = mouse && in(plX1, plY1, plX2, plY2);
		fillRound(g, plX1, plY1, plX2, plY2, u(4), overPlay ? C_PLAY_HOVER : C_PLAY);
		Component play = Component.literal("Play Aura");
		text(g, play, bx + (bw - textW(play)) / 2, by + u(5), C_NAME, true);
	}

	private void drawModel(GuiGraphicsExtractor g, Entry e, int x1, int x2, int y1, int areaTop, int areaH, int bottom) {
		double boxH = Math.min(u(150), areaH * .66), px = boxH / 37, block = 16 * px / 0.9375;
		double cx = (x1 + x2) / 2.0, boxTop = areaTop + (areaH - boxH) / 2, feet = boxTop + boxH - 2.5 * px;
		double ax = Math.atan((cx - mouseRX) / guiScale / 40), ay = Math.atan((boxTop + boxH * .3 - mouseRY) / guiScale / 40);
		double yaw = -ax * 20, headYaw = -ax * 20, headPitch = -ay * 20;
		double tilt = Math.toRadians(7 - ay * 8);
		float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);

		clip(g, x1, y1, x2, bottom);
		List<Auras.Dot> dots = live ? Auras.previewDots(partial) : List.of();
		drawDots(g, dots, false, cx, feet, block, (x2 - x1) / 2.0, tilt);
		Vector2f at = g.pose().transformPosition((float) cx, (float) feet, new Vector2f());
		ModelPip.draw(g, e.color(), at.x, at.y, block / guiScale, yaw, headYaw, headPitch, tilt, fade, partial, clipArea);
		drawDots(g, dots, true, cx, feet, block, (x2 - x1) / 2.0, tilt);
		g.disableScissor();
	}

	private void drawDots(GuiGraphicsExtractor g, List<Auras.Dot> dots, boolean front, double cx, double feet, double block, double halfW, double tilt) {
		double sin = Math.sin(tilt), cos = Math.cos(tilt), near = .75;
		var pose = g.pose();
		for (Auras.Dot d : dots) {
			if (d.z() >= 0 != front) continue;
			double x = d.x(), z = d.z(), r = Math.hypot(x, z), lim = halfW / block - d.size() - .03;
			if (r > near && lim > near) {
				double to = near + (lim - near) * (1 - Math.exp(-(r - near) / (lim - near)));
				x *= to / r;
				z *= to / r;
			}
			double up = d.y() * cos - z * sin, size = 2 * d.size() * block;
			pose.pushMatrix();
			pose.translate((float) (cx + x * block - size / 2), (float) (feet - up * block - size / 2));
			pose.scale((float) (size / 16), (float) (size / 16));
			g.blitSprite(RenderPipelines.GUI_TEXTURED, d.sprite(), 0, 0, 16, 16, fa(d.argb()));
			pose.popMatrix();
		}
	}

	private int tileH(int lines) {
		return 2 + u(ART) + stripLine() + u(FOOT + 10 * (lines - 1));
	}

	private Entry tipEntry;
	private int tipS;
	private Component tipName, tipHex, tipDropped;
	private List<Component> tipInfo = List.of();
	private int tipW, tipH;

	private void buildTip(Entry e, int s) {
		if (e == tipEntry && s == tipS) return;
		tipEntry = e;
		tipS = s;
		int c = DyeluxeText.textColor(e.color()) & 0xFFFFFF;
		tipName = coloured(PiratePopup.shortName(e.name()) + " Dye", c);
		tipHex = coloured(String.format("Hex #%06X", e.color() & 0xFFFFFF), c);
		tipInfo = DyeSources.get(e.name());
		int got = got(e);
		boolean bought = DyeSources.bought(e.name());
		tipDropped = got < 0 ? null : Component.literal(bought ? "You've bought: " : "You've dropped: ").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x8A8D95)))
				.append(coloured(String.valueOf(got), got > 0 ? dye2 & 0xFFFFFF : 0xE8E8EA));
		int w = 24 + 7 + Math.max(font.width(tipName), font.width(tipHex));
		for (Component l : tipInfo) w = Math.max(w, font.width(l));
		if (tipDropped != null) w = Math.max(w, font.width(tipDropped));
		int h = 24 + 11;
		boolean prevBlank = true;
		for (Component l : tipInfo) {
			boolean blank = l.getString().isBlank();
			h += blank ? 7 : (prevBlank ? 0 : 2) + 10;
			prevBlank = blank;
		}
		if (tipDropped != null) h += (tipInfo.isEmpty() ? 0 : 11) + 10;
		tipW = w;
		tipH = h;
	}

	private void drawTooltip(GuiGraphicsExtractor g) {
		Entry e = hovered;
		if (e == null) return;
		int s = Math.max(k, Math.min((int) Math.round(guiScale), k + 1));
		syncData();
		buildTip(e, s);
		int c = DyeluxeText.textColor(e.color()) | 0xFF000000;
		int bw = 3, W = (12 + tipW + 12) * s + 2 * bw, H = (10 + tipH + 11) * s + 2 * bw;
		int mx = (int) Math.floor(mouseRX / s) * s, my = (int) Math.floor(mouseRY / s) * s;
		int cw = W - 6 * s, ch = H - 6 * s;
		int ax = mx + 12 * s, ay = my - 12 * s;
		if (ax + cw > screenW) ax = Math.max(ax - 24 * s - cw, 4 * s);
		if (ay + ch + 3 * s > screenH) ay = screenH - ch - 3 * s;
		int x = ax - 3 * s, y = Math.max(0, ay - 3 * s);
		double was = fade;
		fade = 1;
		fillRound(g, x, y, x + W, y + H, 3 * s + 1, 0xFF000000);
		fillRound(g, x + 1, y + 1, x + W - 1, y + H - 1, 3 * s, mix(C_BORDER, c, 0.45));
		fillRound(g, x + bw, y + bw, x + W - bw, y + H - bw, Math.max(0, 3 * s - 2), mix(C_BG, c, 0.08));
		int cx = x + bw + 12 * s, cy = y + bw + 10 * s;
		head(g, e.name(), false, cx + 12 * s, cy + 12 * s, 24 * s, 28 * s, 0, null);
		textAt(g, tipName, cx + 31 * s, cy + s, s, 0xFFFFFFFF, true);
		textAt(g, tipHex, cx + 31 * s, cy + 13 * s, s, 0xFFFFFFFF, true);
		int ly = cy + 35 * s;
		boolean prevBlank = true;
		for (Component l : tipInfo) {
			if (l.getString().isBlank()) {
				ly += 7 * s;
				prevBlank = true;
				continue;
			}
			if (!prevBlank) ly += 2 * s;
			textAt(g, l, cx, ly, s, 0xFFFFFFFF, true);
			ly += 10 * s;
			prevBlank = false;
		}
		if (tipDropped != null) textAt(g, tipDropped, cx, ly + (tipInfo.isEmpty() ? 0 : 11 * s), s, 0xFFFFFFFF, true);
		fade = was;
	}

	private Choice current() {
		String want = DyeluxeSettings.accentDye();
		for (Choice c : dyes) if (c.name().equals(want)) return c;
		return new Choice(null, 0);
	}

	private void refilter() {
		String q = query.trim().toLowerCase(Locale.ROOT);
		shown = new ArrayList<>();
		if (q.isEmpty() || "random".contains(q)) shown.add(new Choice(null, 0));
		for (Choice c : dyes) if (PiratePopup.shortName(c.name()).toLowerCase(Locale.ROOT).contains(q)) shown.add(c);
		kb = shown.isEmpty() ? -1 : Math.max(-1, Math.min(kb, shown.size() - 1));
		scroll = Math.max(0, Math.min(scroll, Math.max(0, shown.size() - 8)));
	}

	private void openDropdown() {
		open = true;
		accentField.box.setValue("");
		accentField.box.setFocused(false);
		accentField.start = 0;
		query = "";
		kb = -1;
		scroll = 0;
		refilter();
		Choice cur = current();
		for (int i = 0; i < shown.size(); i++) {
			if (Objects.equals(shown.get(i).name(), cur.name())) {
				kb = i;
				scroll = Math.max(0, Math.min(i - 3, shown.size() - 8));
			}
		}
	}

	private void pick(Choice c) {
		DyeluxeSettings.setAccentDye(c.name() == null ? "" : c.name());
		applyAccent();
		open = false;
	}

	private void drawPanel(GuiGraphicsExtractor g) {
		int pad = u(3);
		rowH = u(14);
		visibleRows = Math.min(8, Math.max(1, shown.size()));
		int searchH = u(16) + 2;
		panX2 = ddX2;
		panX1 = panX2 - u(118);
		panY1 = ddY2 + u(2);
		int sy1 = panY1 + 1 + pad, sy2 = sy1 + searchH;
		rowsY = sy2 + pad;
		panY2 = rowsY + visibleRows * rowH + pad + 1;
		frame(g, panX1, panY1, panX2, panY2, u(3), C_PANEL_LINE, C_PANEL);

		int sx1 = panX1 + 1 + pad, sx2 = panX2 - 1 - pad;
		boolean typing = accentField.box.isFocused() || !accentField.box.getValue().isEmpty();
		frame(g, sx1, sy1, sx2, sy2, u(2), typing ? dye2 : C_PSEARCH_LINE, C_PSEARCH_BG);
		accentField.x1 = sx1;
		accentField.y1 = sy1;
		accentField.x2 = sx2;
		accentField.y2 = sy2;
		accentField.textX = sx1 + 1 + u(5);
		accentField.textY = sy1 + 1 + u(4);
		accentField.maxW = sx2 - 1 - u(5) - accentField.textX;
		drawField(g, accentField, searchHint());

		if (shown.isEmpty()) {
			text(g, noMatch(), sx1 + u(5), rowsY + u(3), C_COUNT, false);
			return;
		}
		boolean scrollable = shown.size() > visibleRows;
		int rowX1 = sx1, rowX2 = sx2 - (scrollable ? u(4) : 0);
		int hoverRow = in(rowX1, rowsY, rowX2, rowsY + visibleRows * rowH) ? (int) ((mouseRY - rowsY) / rowH) : -1;
		Choice cur = current();
		for (int v = 0; v < visibleRows; v++) {
			int i = scroll + v;
			if (i >= shown.size()) break;
			Choice c = shown.get(i);
			int y = rowsY + v * rowH;
			if (v == hoverRow || i == kb) fillRound(g, rowX1, y, rowX2, y + rowH, u(2), C_ROW_HOVER);
			boolean sel = Objects.equals(c.name(), cur.name());
			int tx = rowX1 + u(5);
			if (c.name() != null) {
				chip(g, tx, y + u(3), c.hex());
				tx += u(13);
			}
			String label = c.name() == null ? "Random" : PiratePopup.shortName(c.name());
			int color = sel || v == hoverRow || i == kb ? 0xFFFFFFFF : C_ROW_TEXT;
			text(g, Component.literal(fitText(label, rowX2 - u(19) - tx)), tx, y + u(3), color, false);
			if (sel) tick(g, rowX2 - u(12) - u(7), y + u(4), dye2);
			if (c.name() == null && i == 0 && shown.size() > 1) g.fill(rowX1 + u(2), y + rowH - 1, rowX2 - u(2), y + rowH, C_SEP);
		}
		if (scrollable) {
			int trackY1 = rowsY, trackY2 = rowsY + visibleRows * rowH;
			int thumbH = Math.max(u(8), (trackY2 - trackY1) * visibleRows / shown.size());
			int maxScroll = shown.size() - visibleRows;
			int thumbY = trackY1 + (int) Math.round((trackY2 - trackY1 - thumbH) * (scroll / (double) maxScroll));
			fillRound(g, sx2 - u(2), thumbY, sx2, thumbY + thumbH, u(1), C_SCROLL);
		}
	}

	private void ensureVisible() {
		if (kb < 0) return;
		if (kb < scroll) scroll = kb;
		if (kb >= scroll + 8) scroll = kb - 7;
		scroll = Math.max(0, Math.min(scroll, Math.max(0, shown.size() - 8)));
	}

	@Override
	public void mouseMoved(double x, double y) {
		mouseRX = x * guiScale;
		mouseRY = y * guiScale;
		super.mouseMoved(x, y);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		mouseRX = event.x() * guiScale;
		mouseRY = event.y() * guiScale;
		if (event.button() == 0 || event.button() == 1) {
			double mx = mouseRX, my = mouseRY;
			if (animOpen) {
				if (in(apX1, apY1, apX2, apY2)) {
					DyeluxeSettings.Animation[] all = DyeluxeSettings.Animation.values();
					int rh = u(14);
					if (my >= apRowsY && my < apRowsY + all.length * rh) pickAnimation(all[(int) ((my - apRowsY) / rh)]);
				} else {
					animOpen = false;
				}
				return true;
			}
			if (open) {
				if (in(panX1, panY1, panX2, panY2)) {
					if (clickField(accentField, mx, my, event.hasShiftDown())) return true;
					if (my >= rowsY && my < rowsY + visibleRows * rowH && !shown.isEmpty()) {
						int i = scroll + (int) ((my - rowsY) / rowH);
						if (i < shown.size()) pick(shown.get(i));
					}
				} else {
					open = false;
				}
				return true;
			}
			if (overClose()) {
				onClose();
				return true;
			}
			Field f = fields[tab];
			if (in(clearX1, clearY1, clearX2, clearY2)) {
				f.box.setValue("");
				f.box.setFocused(true);
				return true;
			}
			if (clickField(f, mx, my, event.hasShiftDown())) return true;
			int t = tabAt(mx, my);
			if (t >= 0) {
				if (t != tab) startSwitch(t);
				else if (onDyePage()) closeDye();
				return true;
			}
			if (onDyePage()) {
				if (prevTab >= 0 || opening) return true;
				if (in(bkX1, bkY1, bkX2, bkY2)) closeDye();
				else if (in(plX1, plY1, plX2, plY2)) Auras.preview(openDye);
				return true;
			}
			if (tab == TAB_COMPENDIUM && prevTab < 0 && !opening) {
				for (Hit h : chips(pageTop() + u(24))) {
					if (!in(h.x1(), h.y1(), h.x2(), h.y2())) continue;
					chip = h.key().equals(chip) ? null : h.key();
					pageScroll[TAB_COMPENDIUM] = 0;
					return true;
				}
				if (hovered != null && my >= contY1 && my < contY2) {
					openDye(hovered.name());
					return true;
				}
			}
			if (tab == TAB_COMPENDIUM && prevTab < 0 && !opening && in(obX1, obY1, obX2, obY2)) {
				flip("obtained");
				pageScroll[TAB_COMPENDIUM] = 0;
				return true;
			}
			if (my >= contY1 && my < contY2 && prevTab < 0 && !opening) {
				if (tab == TAB_SETTINGS && in(ddX1, ddY1, ddX2, ddY2)) {
					openDropdown();
					return true;
				}
				if (tab == TAB_VISUALS && in(anX1, anY1, anX2, anY2)) {
					animOpen = true;
					return true;
				}
				for (Hit h : hits) {
					if (in(h.x1(), h.y1(), h.x2(), h.y2())) {
						flip(h.key());
						return true;
					}
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (open && scrollY != 0) {
			scroll -= (int) Math.signum(scrollY);
			scroll = Math.max(0, Math.min(scroll, Math.max(0, shown.size() - 8)));
			return true;
		}
		if (animOpen) return true;
		if (onDyePage()) {
			dyeScroll = Math.max(0, Math.min(dyeScroll - (int) Math.round(scrollY * u(20)), dyeMax));
			return true;
		}
		if (scrollY != 0) {
			int step = tab == TAB_COMPENDIUM ? (tileH(1) + u(TILE_GAP)) / 2 : u(20);
			pageScroll[tab] -= (int) Math.round(scrollY * step);
			pageScroll[tab] = Math.max(0, Math.min(pageScroll[tab], pageMax));
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (animOpen) {
			if (event.isEscape()) animOpen = false;
			return true;
		}
		if (open) {
			if (event.isEscape()) {
				if (accentField.box.isFocused()) accentField.box.setFocused(false);
				else open = false;
				return true;
			}
			if (event.isDown()) {
				kb = Math.min(shown.size() - 1, kb + 1);
				ensureVisible();
				return true;
			}
			if (event.isUp()) {
				kb = Math.max(0, kb - 1);
				ensureVisible();
				return true;
			}
			if (event.isConfirmation()) {
				if (!shown.isEmpty()) pick(shown.get(Math.max(0, kb)));
				return true;
			}
			accentField.box.keyPressed(event);
			return true;
		}
		if (onDyePage()) {
			if (event.isEscape()) {
				closeDye();
				return true;
			}
			return super.keyPressed(event);
		}
		Field f = fields[tab];
		if (f.box != null) {
			if (event.isEscape() && f.box.isFocused()) {
				f.box.setFocused(false);
				return true;
			}
			if (!event.isEscape() && f.box.keyPressed(event)) return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (open) {
			if (!accentField.box.isFocused()) accentField.box.setFocused(true);
			accentField.box.charTyped(event);
			return true;
		}
		if (fields[tab].box != null && fields[tab].box.charTyped(event)) return true;
		return super.charTyped(event);
	}
}
