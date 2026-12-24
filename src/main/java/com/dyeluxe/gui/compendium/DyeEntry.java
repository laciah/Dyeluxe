package com.dyeluxe.gui.compendium;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dye.DyeLooks;
import net.minecraft.network.chat.Component;

import java.util.Locale;

record DyeEntry(String name, int colour, int textColour, Component shortName, Component fullName, String searchName) {
	private static final int UNKNOWN = 0xB5B7BD;
	private static final int SOLID = 0xFF000000;

	static DyeEntry of(String name) {
		int colour = SOLID | DyeLooks.hexOf(name, UNKNOWN);
		String shortName = DyeLooks.shortName(name);
		return new DyeEntry(name, colour, ChatText.textColor(colour) | SOLID,
				Component.literal(shortName), Component.literal(shortName + " Dye"), shortName.toLowerCase(Locale.ROOT));
	}
}
