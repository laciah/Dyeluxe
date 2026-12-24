package com.dyeluxe.drop;

import net.minecraft.ChatFormatting;

import java.util.Map;

record ShopPrice(String opener, String amount, ChatFormatting colour) {
	static final Map<String, ShopPrice> BY_DYE = Map.of(
			"Pure Black Dye", new ShopPrice("A cookie-crumblingly expensive", "250,000 Bits", ChatFormatting.AQUA),
			"Pure White Dye", new ShopPrice("A cookie-crumblingly expensive", "250,000 Bits", ChatFormatting.AQUA),
			"Chocolate Dye", new ShopPrice("A deliciously expensive", "40,000,000,000 Chocolate", ChatFormatting.GOLD),
			"Bingo Blue Dye", new ShopPrice("A bingo-tastic", "500 Bingo Points", ChatFormatting.GOLD));
}
