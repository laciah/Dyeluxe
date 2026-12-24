package com.dyeluxe.drop;

import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.hypixel.PlayerRank;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

final class PurchaseText {
	private static final String LEARN_MORE = "\nTalk to Vincent in the Artist's Abode to learn more about this dye!";

	private PurchaseText() {}

	static Component fromShop(String dye) {
		ShopPrice price = ShopPrice.BY_DYE.get(dye);
		MutableComponent message = opening(dye)
				.append(coloured("\n" + price.opener() + " ", ChatFormatting.GRAY))
				.append(coloured(price.amount(), price.colour()))
				.append(coloured(" purchase!", ChatFormatting.GRAY));
		return closing(message);
	}

	static Component fromAuction(String dye, String bid) {
		MutableComponent message = opening(dye);
		if (bid != null) {
			message.append(coloured("\nThey won the bid with ", ChatFormatting.GRAY))
					.append(coloured(bid + " Coins", ChatFormatting.GOLD))
					.append(coloured("!", ChatFormatting.GRAY));
		}
		return closing(message);
	}

	private static MutableComponent opening(String dye) {
		return Component.empty().append("\n").append(wow(dye));
	}

	private static Component wow(String dye) {
		String article = "AEIOU".indexOf(Character.toUpperCase(dye.charAt(0))) >= 0 ? "an" : "a";
		return Component.empty()
				.append(Component.literal("WOW! ").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
				.append(PlayerRank.component())
				.append(coloured(" bought " + article + " ", ChatFormatting.GOLD))
				.append(coloured(dye, DyeLooks.nameColour(dye)))
				.append(coloured("!", ChatFormatting.GOLD));
	}

	private static Component closing(MutableComponent message) {
		return message.append(coloured(LEARN_MORE, ChatFormatting.YELLOW)).append("\n");
	}

	private static Component coloured(String text, ChatFormatting colour) {
		return Component.literal(text).withStyle(colour);
	}
}
