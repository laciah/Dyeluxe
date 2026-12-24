package com.dyeluxe.render;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public final class HeadItem {
	private HeadItem() {}

	public static ItemStack of(String name, String skin) {
		ItemStack head = new ItemStack(Items.PLAYER_HEAD);
		head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile(name, skin)));
		return head;
	}

	public static GameProfile profile(String name, String skin) {
		String textures = "{\"textures\":{\"SKIN\":{\"url\":\"https://textures.minecraft.net/texture/" + skin + "\"}}}";
		String value = Base64.getEncoder().encodeToString(textures.getBytes(StandardCharsets.UTF_8));
		PropertyMap properties = ExtraCodecs.PROPERTY_MAP
				.parse(JsonOps.INSTANCE, JsonParser.parseString("[{\"name\":\"textures\",\"value\":\"" + value + "\"}]"))
				.getOrThrow();
		return new GameProfile(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)), "dye", properties);
	}
}
