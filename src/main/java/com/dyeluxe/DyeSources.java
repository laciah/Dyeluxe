package com.dyeluxe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

final class DyeSources {
	private DyeSources() {}

	private static final int GREY = 0xAAAAAA;
	private static final Map<String, String> TEXT = new HashMap<>();
	private static final Map<String, List<Component>> CACHE = new HashMap<>();

	static {
		Map<String, String> m = TEXT;
		m.put("Aquamarine Dye", "Dropped from killing {5555FF}\uE072 Aquatic Sea\n{5555FF}Creatures{}.");
		m.put("Archfiend Dye", "Dropped from rolling a fancy dice.");
		m.put("Bone Dye", "{55FF55}1{}/{55FF55}3M {}drop from killing {FFFFFF}Skeletons{}.");
		m.put("Brass Dye", "Dropped from trading with visitors in\n\uE067 {55FF55}The Garden{}.");
		m.put("Brick Red Dye", "Dropped from killing a {FF5555}Tarantula\n{FF5555}Broodfather{}.");
		m.put("Byzantium Dye", "Dropped from killing a {AA00AA}Voidgloom\n{AA00AA}Seraph{}.");
		m.put("Carmine Dye", "Dropped from killing {FF5555}\uE07D Magmatic Sea\n{FF5555}Creatures{}.");
		m.put("Celadon Dye", "Dropped from killing specific mobs in\n{FF55FF}The Rift{}.");
		m.put("Celeste Dye", "Dropped from killing a {FFFFFF}Sven\n{FFFFFF}Packmaster{}.");
		m.put("Cyclamen Dye", "Dropped from killing mobs in the \uE067\n{FF5555}Crimson Isle{}.");
		m.put("Dung Dye", "Dropped from vacuuming {00AA00}\uE07F Pests{} in\nthe \uE067 {55FF55}The Garden{}.");
		m.put("Emerald Dye", "Dropped from capturing critters in\nthe {00AA00}Critter Safari{}.");
		m.put("Flame Dye", "Dropped from killing an {FFAA00}Inferno\n{FFAA00}Demonlord{}.");
		m.put("Fossil Dye", "{55FF55}1{}/{55FF55}125k {}drop from the {FFAA00}Fossil\n{FFAA00}Excavator{} in the \uE067 {55FFFF}Glacite Tunnels{}.");
		m.put("Frostbitten Dye", "Dropped from looting {55FFFF}Frozen\n{55FFFF}Corpses{} in the \uE067 {55FFFF}Glacite Mineshafts{}.");
		m.put("Holly Dye", "{55FF55}1{}/{55FF55}8k {}drop from opening {FF5555}Red Gifts{}.");
		m.put("Iceberg Dye", "Dropped from killing {FFFFFF}\uE079 Frozen Sea\n{FFFFFF}Creatures{}.");
		m.put("Jade Dye", "{55FF55}1{}/{55FF55}100k {}drop from completing {FF55FF}Crystal\n{FF55FF}Nucleus{} runs in the \uE067 {AA00AA}Crystal\n{AA00AA}Hollows{}.");
		m.put("Livid Dye", "{55FF55}1{}/{55FF55}5k {}drop from {555555}Bedrock Chests{} for\ncompleting {FF5555}Master Mode The\n{FF5555}Catacombs Floor V{}.");
		m.put("Mango Dye", "Dropped from {00AA00}Tree Gifts{}.");
		m.put("Matcha Dye", "Dropped from killing a {00AA00}Revenant\n{00AA00}Horror{}.");
		m.put("Midnight Dye", "Dropped from killing {FFAA00}\uE082 Spooky Mobs\nand {FFAA00}Sea Creatures{}.");
		m.put("Mocha Dye", "Dropped from brewing potions.");
		m.put("Mythological Dye", "Dropped from killing {00AA00}\u273F Mythological\nmobs from Diana's {00AA00}Mythological Ritual{}.");
		m.put("Nadeshiko Dye", "Dropped from completing {FF55FF}Superpairs\nin the Experimentation Table.");
		m.put("Necron Dye", "{55FF55}1{}/{55FF55}2.5k {}drop from {FF5555}Master Mode The\n{FF5555}Catacombs Floor VII{}.");
		m.put("Nyanza Dye", "{55FF55}1{}/{55FF55}100k {}drop from completing a Mining\nCommission.");
		m.put("Pearlescent Dye", "Dropped from killing mobs in \uE067 {FF55FF}The\n{FF55FF}End{}.");
		m.put("Pelt Dye", "Dropped from killing Trapper Animals\nin the \uE067 {FFFF55}Mushroom Desert{}.");
		m.put("Periwinkle Dye", "Dropped from killing {AA00AA}Runic {}mobs.");
		m.put("Sangria Dye", "Dropped from killing a {AA0000}Riftstalker\n{AA0000}Bloodfiend{}.");
		m.put("Secret Dye", "{55FF55}1{}/{55FF55}250k {}drop from Dungeon Secrets.");
		m.put("Tentacle Dye", "Dropped from defeating {FF5555}Kuudra{}.");
		m.put("Treasure Dye", "Dropped from fishing {FFAA00}Treasure{}.");
		m.put("Wild Strawberry Dye", "Dropped from farming crops.");
		m.put("Bingo Blue Dye", "Bought from the {55FFFF}Bingo Shop{}.");
		m.put("Chocolate Dye", "Bought in the {FFAA00}Chocolate Factory{}.");
		m.put("Dark Purple Dye", "Bought at the {AA00AA}Dark Auction{}.");
		m.put("Pure Black Dye", "Bought with {55FFFF}Bits{} from the\n{FFAA00}Community Shop{}.");
		m.put("Pure White Dye", "Bought with {55FFFF}Bits{} from the\n{FFAA00}Community Shop{}.");
	}

	static boolean bought(String dye) {
		String t = TEXT.get(dye);
		return t != null && t.startsWith("Bought");
	}

	static List<Component> get(String dye) {
		return CACHE.computeIfAbsent(dye, d -> {
			String t = TEXT.get(d);
			return t == null ? List.of() : parse(t);
		});
	}

	private static List<Component> parse(String text) {
		List<Component> lines = new ArrayList<>();
		for (String line : text.split("\n")) {
			MutableComponent out = Component.empty();
			int color = GREY, i = 0;
			while (i < line.length()) {
				int open = line.indexOf('{', i);
				int end = open < 0 ? line.length() : open;
				if (end > i) out.append(Component.literal(line.substring(i, end)).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color))));
				if (open < 0) break;
				int close = line.indexOf('}', open);
				String hex = line.substring(open + 1, close);
				color = hex.isEmpty() ? GREY : Integer.parseInt(hex, 16);
				i = close + 1;
			}
			lines.add(out);
		}
		return List.copyOf(lines);
	}
}
