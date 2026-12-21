package com.dyeluxe;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public final class DyeluxeText {
	public record Run(String text, String color, boolean bold) {}

	private static boolean sending;

	private DyeluxeText() {}

	static final int[] LOGO = {0xFF5555, 0xFF9000, 0xFFDE2F, 0x55FF55, 0x55FFFF, 0x5B8CFF, 0xD16BFF};

	public static net.minecraft.network.chat.MutableComponent prefix() {
		return Component.empty().withStyle(ChatFormatting.GRAY)
				.append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY))
				.append(Component.literal("Dyelux").withStyle(RAINBOW))
				.append(Component.literal("e").withStyle(RAINBOW_END))
				.append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
	}

	private static final Style RAINBOW = Style.EMPTY.withColor(0xFFFFFF)
			.withFont(new net.minecraft.network.chat.FontDescription.Resource(net.minecraft.resources.Identifier.fromNamespaceAndPath("dyeluxe", "logo")));
	private static final Style RAINBOW_END = Style.EMPTY.withColor(0xFFFFFF)
			.withFont(new net.minecraft.network.chat.FontDescription.Resource(net.minecraft.resources.Identifier.fromNamespaceAndPath("dyeluxe", "logo_end")));

	static net.minecraft.network.chat.MutableComponent logo(String word) {
		net.minecraft.network.chat.MutableComponent c = Component.empty();
		for (int i = 0; i < word.length(); i++) c.append(letter(String.valueOf(word.charAt(i)), LOGO[i % LOGO.length]));
		return c;
	}

	private static Component letter(String text, int rgb) {
		return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
	}

	public static int textColor(int rgb) {
		return (rgb & 0xFFFFFF) == 0 ? (rgb & 0xFF000000) | 0x484848 : rgb;
	}

	public static String plain(Component message) {
		String text = ChatFormatting.stripFormatting(message.getString());
		return text == null ? "" : text;
	}

	public static List<Run> styledPieces(Component message) {
		List<Run> pieces = new ArrayList<>();
		message.visit((base, text) -> {
			Style style = base;
			StringBuilder current = new StringBuilder();
			for (int i = 0; i < text.length(); i++) {
				char c = text.charAt(i);
				if (c == '§' && i + 1 < text.length()) {
					ChatFormatting format = ChatFormatting.getByCode(Character.toLowerCase(text.charAt(i + 1)));
					i++;
					if (format == null) continue;
					add(pieces, current, style);
					style = format == ChatFormatting.RESET ? base : style.applyLegacyFormat(format);
				} else {
					current.append(c);
				}
			}
			add(pieces, current, style);
			return Optional.empty();
		}, Style.EMPTY);
		return pieces;
	}

	private static void add(List<Run> pieces, StringBuilder text, Style style) {
		if (text.isEmpty()) return;
		TextColor color = style.getColor();
		pieces.add(new Run(text.toString(), color == null ? null : color.serialize(), style.isBold()));
		text.setLength(0);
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

	static boolean testing;

	static String legacy(Component message) {
		StringBuilder out = new StringBuilder();
		String[] last = {null};
		message.visit((style, text) -> {
			if (text.isEmpty()) return java.util.Optional.empty();
			TextColor color = style.getColor();
			ChatFormatting f = null;
			if (color != null) {
				for (ChatFormatting c : ChatFormatting.values()) {
					TextColor tc = TextColor.fromLegacyFormat(c);
					if (tc != null && tc.getValue() == color.getValue()) { f = c; break; }
				}
			}
			String code = (f == null ? "" : f.toString()) + (style.isBold() ? "§l" : "");
			if (!code.isEmpty() && !code.equals(last[0])) out.append(code);
			last[0] = code;
			out.append(text);
			return java.util.Optional.empty();
		}, Style.EMPTY);
		return out.toString();
	}

	public static void sendQuiet(Component message) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		client.gui.hud.getChat().addServerSystemMessage(message);
	}

	public static boolean isOwn(String plain) {
		return sending || plain.startsWith("[Dyeluxe] ") || BOUGHT.matcher(plain).matches();
	}

	private static final java.util.regex.Pattern BOUGHT = java.util.regex.Pattern.compile("WOW! .* bought an? .+ Dye!");
}
