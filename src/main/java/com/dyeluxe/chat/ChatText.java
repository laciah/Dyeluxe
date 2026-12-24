package com.dyeluxe.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;

import java.util.List;
import java.util.regex.Pattern;

public final class ChatText {
	private static final int[] LOGO = {0xFF5555, 0xFF9000, 0xFFDE2F, 0x55FF55, 0x55FFFF, 0x5B8CFF, 0xD16BFF};
	private static final int LONGEST = 1024;
	private static final int READABLE_BLACK = 0x484848;
	private static final Pattern BOUGHT = Pattern.compile("WOW! .* bought an? .+ Dye!");

	private static boolean sending;

	private ChatText() {}

	public static MutableComponent prefix() {
		return Component.empty().withStyle(ChatFormatting.GRAY)
				.append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY))
				.append(logo("Dyeluxe"))
				.append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
	}

	public static MutableComponent logo(String word) {
		MutableComponent logo = Component.empty();
		for (int index = 0; index < word.length(); index++) logo.append(letter(word.charAt(index), LOGO[index % LOGO.length]));
		return logo;
	}

	private static Component letter(char letter, int rgb) {
		return Component.literal(String.valueOf(letter)).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
	}

	public static int textColor(int rgb) {
		boolean black = ARGB.transparent(rgb) == 0;
		return black ? ARGB.color(ARGB.alpha(rgb), READABLE_BLACK) : rgb;
	}

	public static String plain(Component message) {
		String text = ChatFormatting.stripFormatting(message.getString());
		return text == null ? "" : text;
	}

	public static List<TextPiece> styledPieces(Component message) {
		TextPieceReader reader = new TextPieceReader();
		message.visit(reader, Style.EMPTY);
		return reader.pieces();
	}

	public static boolean tooLong(String plain) {
		return plain.length() > LONGEST;
	}

	public static boolean isOwn(String plain) {
		return sending || plain.startsWith("[Dyeluxe] ") || BOUGHT.matcher(plain).matches();
	}

	public static void send(Component message) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		sending = true;
		try {
			client.player.sendSystemMessage(message);
		} finally {
			sending = false;
		}
	}

	public static void sendQuiet(Component message) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		client.gui.hud.getChat().addServerSystemMessage(message);
	}
}
