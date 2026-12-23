package com.dyeluxe;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.mojang.authlib.GameProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;

final class SlayerDrops {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	enum Drop {
		WARDEN_HEART("Warden Heart", "19a3b5fab01dfabf1f8a814440a8ce80de109b135a51aef225c9ee98fe447e0"),
		SHARD_OF_THE_SHREDDED("Shredded Sinew", "b10857e872711e7e6925c9ef1115353b47f58ef07eb5c2d565f1f86023e7a284"),
		SEVERED_HAND("Severed Hand", "111ee65b56d50cd1ef81a7d33ae2421927592ccd92ad7c2ec4fb1aac29ba422f"),
		SCYTHE_BLADE("Scythe Blade", ChatFormatting.GOLD, () -> Items.DIAMOND, true, null),
		PARAGON_SHARD("Paragon Shard", "75b449420f3c1891bf663c0623f1210bbbe066866cdc4c8da1cd1f9cbfa1eee"),
		PRIMORDIAL_EYE("Primordial Eye", "aad44b4c4635648d5bd21210dcb6b314d489dcd75bc7932c5690e12d88982a34"),
		ENSNARED_SNAIL("Ensnared Snail", "64532b7e0fbd976d559fbb218d9f4e53c9354f68b1f363c0482127092724274d"),
		SHRIVELED_WASP("Shriveled Wasp", "1ddc903ba80f44000fecef7cccf27fae6f0dcb2d094c567592bf2c1db4b2e970"),
		DIGESTED_MOSQUITO("Digested Mosquito", ChatFormatting.GOLD, () -> Items.ROTTEN_FLESH, false, null),
		PLASMA_NUCLEUS("Plasma Nucleus", ChatFormatting.GOLD, () -> Items.DYE.purple(), false, null),
		SOUL_OF_THE_OMEGA("Soul of the Omega", ChatFormatting.GOLD, () -> Items.PAPER, false, "wolf/spirit_of_the_omega"),
		POINTY_EYE("Pointy Eye", ChatFormatting.GOLD, () -> Items.PAPER, false, "wolf/pointy_eye"),
		NATURE_SPIRIT("Nature Spirit", ChatFormatting.GOLD, () -> Items.PAPER, false, "wolf/nature_spirit"),
		EVER_REGENERATING_HEART("Ever Regenerating Heart", ChatFormatting.GOLD, () -> Items.PAPER, false, "wolf/ever_regenerating_heart"),
		OVERFLUX_CAPACITOR("Overflux Capacitor", ChatFormatting.DARK_PURPLE, () -> Items.QUARTZ, true, null),
		SLAYENT_RING("Slayen't Ring", ChatFormatting.DARK_PURPLE, () -> Items.PAPER, false, "wolf/slayent_ring"),
		JUDGEMENT_CORE("Judgement Core", "95f3726f6bfbc81f07025f1d6cbec7f8f7fa7abdf3a0a86b8197e092214860ba"),
		ENDSTONE_IDOL("End Stone Idol", "c24d46459b70b9ad641506f97b8d93349d8705d0935ebbf16012fad3aca32cb4"),
		EXCEEDINGLY_RARE_ENDER_ARTIFACT_UPGRADER("Exceedingly Rare Ender Artifact Upgrade", "1259231a946987ea53141789a09496f098d6ecac412a01e0a24c906a99fdbd9a"),
		ENCHANTED_BOOK_BUNDLE_THE_ONE("Enchanted Book Bundle", "e5be22b5d4a875d77df3f7710ff4578ef27939a9684cbdb3d31d973f166849"),
		UNFANGED_VAMPIRE_PART("Unfanged Vampire Part", "e1883eb5e47ceeed02063fb8ec0f7584717ac8c79521ae32cf0606ebcf740e70"),
		MCGRUBBER_BURGER("McGrubber's Burger", ChatFormatting.DARK_PURPLE, "d33ddb92cb6b3a79280b8bdced8976aeab13a4bffeaef2d46d828bd91dee0f3e"),
		SHARPNESS_VII("Sharpness VII", ChatFormatting.DARK_PURPLE, () -> Items.ENCHANTED_BOOK, false, null),
		SUBZERO_INVERTER("Subzero Inverter", ChatFormatting.GOLD, () -> Items.PAPER, false, "blaze/pets_related/subzero_inverter"),
		WILSON_ENGINEERING_PLANS("Wilson's Engineering Plans", ChatFormatting.GOLD, () -> Items.PAPER, true, null),
		HIGH_CLASS_ARCHFIEND_DICE("High Class Archfiend Dice", "165c194fac1aeefe03f73e581a6ad31f706e2a6ad25fc83d127e99e6b5eee510"),
		SMOLDERING_VI("Smoldering VI", ChatFormatting.BLUE, () -> Items.ENCHANTED_BOOK, false, null);

		final String label;
		final ChatFormatting color;
		private final Supplier<Item> item;
		private final boolean glint;
		private final Identifier model;
		private final String skin;

		Drop(String label, String skin) {
			this(label, ChatFormatting.GOLD, skin);
		}

		Drop(String label, ChatFormatting color, String skin) {
			this(label, color, () -> Items.PLAYER_HEAD, false, null, skin);
		}

		Drop(String label, ChatFormatting color, Supplier<Item> item, boolean glint, String model) {
			this(label, color, item, glint, model, null);
		}

		Drop(String label, ChatFormatting color, Supplier<Item> item, boolean glint, String model, String skin) {
			this.label = label;
			this.color = color;
			this.item = item;
			this.glint = glint;
			this.model = model == null ? null : Identifier.fromNamespaceAndPath("hypixel_skyblock", "item/slayer/" + model);
			this.skin = skin;
		}

		private GameProfile profile() {
			String json = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + skin + "\"}}}";
			return DyeDropAnimation.profile(name(), Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
		}

		boolean needsPack() {
			return model != null;
		}

		private boolean packLoaded() {
			return Minecraft.getInstance().getResourceManager().getResource(model.withPath(path -> "items/" + path + ".json")).isPresent();
		}

		ItemStack stack() {
			if (needsPack() && !packLoaded()) return new ItemStack(Items.PAPER);
			ItemStack stack = new ItemStack(item.get());
			if (skin != null) stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile()));
			if (glint) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
			if (model != null) stack.set(DataComponents.ITEM_MODEL, model);
			if (this != PARAGON_SHARD && this != SHARPNESS_VII && this != SMOLDERING_VI) {
				CompoundTag id = new CompoundTag();
				id.putString("id", name());
				stack.set(DataComponents.CUSTOM_DATA, CustomData.of(id));
			}
			return stack;
		}
	}

	private static final Pattern DROP = Pattern.compile("(?<title>(?:(?:VERY |CRAZY )?RARE|INSANE) DROP!)\\s+\\(?(?<item>.+?)\\)?(?:\\s+\\(\\+[^()]*Magic Find\\))?");
	private static final Pattern HELMET = Pattern.compile("(?:JACKPOT! You just (?<doubled>DOUBLED)|WOMP WOMP! You just DELETED) an? (?<item>.+?)(?: x[\\d,]+)?!");
	private static final Pattern BOOK = Pattern.compile("Enchanted Book \\((.+)\\)");

	record Title(String text, int color) {}

	private static final Title LOST = new Title("You Deleted", 0xFF5555);

	record Got(Drop drop, Title title, ItemStack stack, Future<?> skin, TotemDice.Mode fate) {
		boolean two() {
			return fate == TotemDice.Mode.DOUBLED;
		}

		Title shown() {
			return fate == TotemDice.Mode.DELETED ? LOST : title;
		}

		Component label() {
			var name = Component.literal(drop.label);
			return two() ? name.append(Component.literal(" x2").withStyle(ChatFormatting.GREEN)) : name;
		}

		Got with(TotemDice.Mode now) {
			return new Got(drop, title, stack, skin, now);
		}
	}

	record Helmet(Drop drop, boolean doubled) {}

	private record Early(TotemDice.Mode fate, long at) {}

	private static final List<Got> WAITING = new ArrayList<>();
	private static final Map<Drop, Early> EARLY = new EnumMap<>(Drop.class);
	private static final long EARLY_NS = 1_000_000_000L;
	private static final int GROUP_TICKS = 2, SKIN_TICKS = 20, MOST_WAITING = 4 * TotemDice.MAX_ROW;
	private static final int NAME_GAP = 4, SIDE = 14, PAD = 3;
	private static final float PLATE = 0.25f;
	private static List<Got> showing = List.of();
	private static int hold;

	private SlayerDrops() {}

	static void init() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("dyeluxe", "slayer_drop"), SlayerDrops::render);
		ClientTickEvents.END_CLIENT_TICK.register(SlayerDrops::tick);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			if (DyeluxeSettings.slayerDrops()) warmHeads();
		}));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			WAITING.clear();
			EARLY.clear();
		}));
	}

	static void warmHeads() {
		var skins = Minecraft.getInstance().getSkinManager();
		for (Drop d : Drop.values()) if (d.skin != null) skins.get(d.profile());
	}

	static void onMessage(Component message) {
		if (!DyeluxeSettings.slayerDrops()) return;
		try {
			if (DyeluxeSettings.slayerHelmet()) helmet(message);
			play(message);
		} catch (Exception e) {
			LOGGER.error("[Dyeluxe] Failed to play slayer drop animation", e);
		}
	}

	private static final Pattern GAPS = Pattern.compile("[ \\t]+");

	private static String line(Component message) {
		String plain = DyeluxeText.plain(message);
		return DyeluxeText.tooLong(plain) ? "" : GAPS.matcher(plain.strip()).replaceAll(" ");
	}

	static Drop read(Component message) {
		Matcher m = DROP.matcher(line(message));
		if (!m.matches()) return null;
		return named(m.group("item"), message);
	}

	static Helmet readHelmet(Component message) {
		Matcher m = HELMET.matcher(line(message));
		if (!m.matches()) return null;
		Drop drop = named(m.group("item"), message);
		return drop == null ? null : new Helmet(drop, m.group("doubled") != null);
	}

	private static Drop named(String name, Component message) {
		String item = name.replace('\u2019', '\'').replaceFirst("^(?:\\d+x\\s+)?[^A-Za-z0-9]*", "").strip();
		Matcher book = BOOK.matcher(item);
		if (book.matches()) item = book.group(1);
		if (item.startsWith(Drop.ENCHANTED_BOOK_BUNDLE_THE_ONE.label)) {
			return item.contains("The One") || goldBundle(message) ? Drop.ENCHANTED_BOOK_BUNDLE_THE_ONE : null;
		}
		if (item.equals("Exceedingly Rare Ender Artifact Upgrader")) return Drop.EXCEEDINGLY_RARE_ENDER_ARTIFACT_UPGRADER;
		for (Drop d : Drop.values()) if (d.label.equals(item)) return d;
		return null;
	}

	private static boolean goldBundle(Component message) {
		for (DyeluxeText.Run r : DyeluxeText.styledPieces(message)) {
			if (r.text().contains("Bundle")) return "gold".equals(r.color()) || "#FFAA00".equalsIgnoreCase(r.color());
		}
		return false;
	}

	static Title title(Component message) {
		Matcher m = DROP.matcher(line(message));
		String text = m.matches() ? m.group("title") : "RARE DROP!";
		for (DyeluxeText.Run r : DyeluxeText.styledPieces(message)) {
			if (!r.text().contains("DROP!") || r.color() == null) continue;
			var color = TextColor.parseColor(r.color()).result();
			if (color.isPresent()) return new Title(text, color.get().getValue());
		}
		return new Title(text, text.startsWith("INSANE") ? 0xFF5555 : text.startsWith("CRAZY") ? 0xFF55FF : text.startsWith("VERY") ? 0xAA00AA : 0x55FFFF);
	}

	static void play(Component message) {
		Drop drop = read(message);
		if (drop == null) return;
		Title title = title(message);
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			ItemStack stack = drop.stack();
			ResolvableProfile face = stack.get(DataComponents.PROFILE);
			queue(new Got(drop, title, stack, face == null ? null : client.playerSkinRenderCache().lookup(face), TotemDice.Mode.NONE), System.nanoTime());
		});
	}

	static void helmet(Component message) {
		Helmet helmet = readHelmet(message);
		if (helmet != null) Minecraft.getInstance().execute(() -> decide(helmet, System.nanoTime()));
	}

	static void queue(Got got, long now) {
		if (WAITING.size() >= MOST_WAITING) return;
		if (WAITING.isEmpty()) hold = GROUP_TICKS;
		Early early = EARLY.remove(got.drop());
		WAITING.add(early == null || now - early.at() > EARLY_NS ? got : got.with(early.fate()));
	}

	static void decide(Helmet helmet, long now) {
		TotemDice.Mode fate = helmet.doubled() ? TotemDice.Mode.DOUBLED : TotemDice.Mode.DELETED;
		if (settle(WAITING, helmet.drop(), fate)) return;
		if (TotemDice.smallCanChange() && settle(showing, helmet.drop(), fate)) {
			TotemDice.place(stacks(), fates());
			return;
		}
		EARLY.put(helmet.drop(), new Early(fate, now));
	}

	private static boolean settle(List<Got> drops, Drop drop, TotemDice.Mode fate) {
		for (int i = 0; i < drops.size(); i++) {
			Got got = drops.get(i);
			if (got.drop() != drop || got.fate() != TotemDice.Mode.NONE) continue;
			drops.set(i, got.with(fate));
			return true;
		}
		return false;
	}

	private static List<ItemStack> stacks() {
		return showing.stream().map(Got::stack).toList();
	}

	private static List<TotemDice.Mode> fates() {
		return showing.stream().map(Got::fate).toList();
	}

	private static List<Boolean> twos() {
		return showing.stream().map(Got::two).toList();
	}

	static List<Got> waiting() {
		return WAITING;
	}

	private static void tick(Minecraft client) {
		if (WAITING.isEmpty() || --hold > 0) return;
		if (client.player == null || client.player.itemActivation().isActive() || PiratePopup.busy()) return;
		if (hold > -SKIN_TICKS && WAITING.stream().limit(TotemDice.MAX_ROW).anyMatch(got -> got.skin() != null && !got.skin().isDone())) return;
		List<Got> now = new ArrayList<>();
		while (!WAITING.isEmpty() && now.size() < TotemDice.MAX_ROW) now.add(WAITING.removeFirst());
		showing = now;
		try {
			TotemDice.playSmall(client, stacks(), fates());
		} catch (Exception e) {
			showing = List.of();
			LOGGER.error("[Dyeluxe] Failed to play slayer drop animation", e);
		}
	}

	static float nameAlpha(float f) {
		return soft((f - TotemDice.NAME_IN) / 0.1f) * (1 - soft((f - TotemDice.NAME_OUT + 0.14f) / 0.14f));
	}

	private static float soft(float t) {
		float x = Math.clamp(t, 0f, 1f);
		return x * x * (3 - 2 * x);
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (!DyeluxeSettings.slayerNames() || showing.isEmpty() || client.player == null || TotemDice.mode() != TotemDice.Mode.SMALL) return;
		var act = client.player.itemActivation();
		if (!act.isActive()) return;
		float partial = delta.getGameTimeDeltaPartialTick(true);
		int alpha = Math.round(255 * nameAlpha((40 - act.ticks() + partial) / 40f));
		if (alpha < 8) return;
		Font font = client.font;
		int n = showing.size(), high = client.getWindow().getHeight(), wide = client.getWindow().getWidth();
		float shrink = TotemDice.shrink(wide / (float) high);
		float[] middle = TotemDice.middles(twos());
		int px = Math.max(1, Math.round(high / 288f));
		for (Got got : showing) {
			int longest = font.width(heading(got.shown()));
			for (String word : got.label().getString().split(" ")) longest = Math.max(longest, font.width(word));
			px = Math.max(1, Math.min(px, (int) (slot(got, n, shrink, wide, high) / (longest + SIDE))));
		}
		int bottom = Math.round(high * (0.5f - TotemDice.reach() * shrink)) - NAME_GAP * px;
		var pose = g.pose();
		pose.pushMatrix();
		pose.scale(1 / (float) client.getWindow().getGuiScale());
		for (int i = 0; i < n; i++) {
			Got got = showing.get(i);
			Component heading = heading(got.shown()), label = got.label();
			float slot = slot(got, n, shrink, wide, high), room = slot - SIDE * px;
			TextColor color = TextColor.fromLegacyFormat(got.drop().color);
			int big = Math.round(px * 1.6f);
			if (n > 1 || font.width(label) * big > room) big = px;
			List<FormattedCharSequence> lines = font.split(label, (int) (room / big));
			int core = font.width(heading) * px;
			for (FormattedCharSequence text : lines) core = Math.max(core, font.width(text) * big);
			int tall = 2 * PAD * px + 11 * px + (9 * lines.size() - 2) * big;
			int top = Math.max(px, bottom - tall), total = Math.min(core + 2 * SIDE * px, (int) slot);
			float mid = wide / 2f + middle[i] * shrink * high;
			plate(g, Math.round(mid - total / 2f), top, total, tall, Math.min(total / 2, (total - core) / 2 + 8 * px), Math.round(alpha * PLATE) << 24);
			int y = top + PAD * px;
			line(g, font, heading.getVisualOrderText(), mid, y, px, alpha << 24 | got.shown().color());
			y += 10 * px;
			for (FormattedCharSequence text : lines) {
				line(g, font, text, mid, y, big, alpha << 24 | (color == null ? 0xFFFFFF : color.getValue()));
				y += 9 * big;
			}
		}
		pose.popMatrix();
	}

	private static float slot(Got got, int n, float shrink, int wide, int high) {
		return n == 1 ? wide : TotemDice.width(got.two()) * shrink * high;
	}

	private static Component heading(Title title) {
		return Component.literal(title.text()).withStyle(ChatFormatting.BOLD);
	}

	private static void line(GuiGraphicsExtractor g, Font font, FormattedCharSequence text, float mid, int y, int size, int color) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(Math.round(mid - (font.width(text) - 1) * size / 2f), y);
		pose.scale(size);
		g.text(font, text, 0, 0, color, true);
		pose.popMatrix();
	}

	private static void plate(GuiGraphicsExtractor g, int x, int y, int width, int height, int fade, int color) {
		var pose = g.pose();
		g.fill(x + fade, y, x + width - fade, y + height, color);
		pose.pushMatrix();
		pose.translate(x, y);
		pose.rotate((float) (-Math.PI / 2));
		g.fillGradient(-height, 0, 0, fade, 0, color);
		g.fillGradient(-height, width - fade, 0, width, color, 0);
		pose.popMatrix();
	}
}
