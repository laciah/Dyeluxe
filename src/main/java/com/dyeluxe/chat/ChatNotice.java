package com.dyeluxe.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

public enum ChatNotice {
	SUCCESS(ChatFormatting.GREEN), HINT(ChatFormatting.YELLOW), WARNING(ChatFormatting.RED);

	private final ChatFormatting colour;

	ChatNotice(ChatFormatting colour) {
		this.colour = colour;
	}

	public MutableComponent line(String text) {
		return ChatText.prefix().append(Component.literal(text).withStyle(colour));
	}

	public MutableComponent line(String text, String onHover) {
		Component more = Component.literal(onHover).withStyle(ChatFormatting.GRAY);
		return line(text).withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(more)));
	}

	public void show(String text) {
		ChatText.sendQuiet(line(text));
	}

	public void show(String text, String onHover) {
		ChatText.sendQuiet(line(text, onHover));
	}
}
