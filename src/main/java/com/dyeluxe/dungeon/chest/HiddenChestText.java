package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dungeon.loot.TileColour;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class HiddenChestText {
	static final String CONTENTS = "Contents";
	private static final String COST = "Cost";
	private static final String BANK_NOTE = "NOTE:";
	private static final String COINS = " Coins";
	private static final String KEY = " Key";
	private static final Set<String> LAST_LINES = Set.of("Click to open!", "Can't open another chest!");
	private static final List<TileColour> QUESTION_MARKS = List.of(TileColour.COMMON, TileColour.RARE, TileColour.EPIC,
			TileColour.LEGENDARY, TileColour.JACKPOT);

	private enum Part { NAME, CONTENTS, COST, BANK_NOTE, OTHER }

	private HiddenChestText() {}

	static List<Component> of(List<Component> lines) {
		List<Component> shown = new ArrayList<>();
		Part part = Part.NAME;
		for (Component line : lines) {
			String text = ChatText.plain(line).strip();
			if (LAST_LINES.contains(text)) {
				shown.add(Component.empty());
				shown.add(line);
				return shown;
			}
			Part next = partAfter(part, text);
			if (next == Part.CONTENTS && part != Part.CONTENTS) shown.add(inside());
			part = next;
			if (text.isEmpty() || text.equals(COST)) continue;
			if (part == Part.COST) shown.add(cost(line, text));
			if (part == Part.NAME || part == Part.OTHER) shown.add(line);
		}
		return shown;
	}

	private static Part partAfter(Part part, String text) {
		if (text.equals(CONTENTS)) return Part.CONTENTS;
		if (text.equals(COST)) return Part.COST;
		if (text.startsWith(BANK_NOTE)) return Part.BANK_NOTE;
		return text.isEmpty() && part != Part.CONTENTS ? Part.OTHER : part;
	}

	private static Component inside() {
		MutableComponent inside = label("Inside:");
		for (TileColour colour : QUESTION_MARKS) inside.append(Component.literal(" ?").withColor(colour.colour()));
		return inside;
	}

	private static Component cost(Component line, String text) {
		if (text.endsWith(COINS)) return label("Cost: ").append(Component.literal("???" + COINS).withStyle(ChatFormatting.GOLD));
		return text.endsWith(KEY) ? label("Needs: ").append(line) : line;
	}

	private static MutableComponent label(String text) {
		return Component.empty().withStyle(ChatFormatting.GRAY).append(text);
	}
}
