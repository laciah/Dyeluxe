package com.dyeluxe.dye;

import net.minecraft.ChatFormatting;

import java.util.HexFormat;
import java.util.List;

record Dye(String name, DyeGroup group, ChatFormatting nameColour, int hex, String skin, boolean displayOnly, String sources) {
	private static final String DISPLAY_ONLY = "display only";
	private static final int NAME = 0;
	private static final int GROUP = 1;
	private static final int NAME_COLOUR = 2;
	private static final int HEX = 3;
	private static final int SKIN = 4;
	private static final int NOTE = 5;

	static Dye read(String title, List<String> sources) {
		String[] parts = title.split(" \\| ");
		boolean displayOnly = parts.length > NOTE && parts[NOTE].equals(DISPLAY_ONLY);
		return new Dye(
				parts[NAME],
				DyeGroup.named(parts[GROUP]),
				ChatFormatting.getByCode(parts[NAME_COLOUR].charAt(0)),
				HexFormat.fromHexDigits(parts[HEX]),
				parts[SKIN],
				displayOnly,
				String.join("\n", sources));
	}
}
