package com.dyeluxe.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import java.io.Reader;
import java.util.Optional;

public final class SkullTexture {
	private static final int DEEPEST_MODEL = 4;

	private SkullTexture() {}

	public static PlayerSkin whenLoaded(ResolvableProfile profile) {
		return Minecraft.getInstance().playerSkinRenderCache().lookup(profile)
				.getNow(Optional.empty()).map(PlayerSkinRenderCache.RenderInfo::playerSkin).orElse(null);
	}

	public static Identifier of(ItemStack stack) {
		Minecraft client = Minecraft.getInstance();
		ResolvableProfile profile = stack.get(DataComponents.PROFILE);
		if (profile != null) return client.playerSkinRenderCache().getOrDefault(profile).playerSkin().body().texturePath();

		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model == null) return null;
		Identifier modelFile = model.withPath(path -> "items/" + path + ".json");
		Optional<Resource> file = client.getResourceManager().getResource(modelFile);
		if (file.isEmpty()) return null;
		try (Reader reader = file.get().openAsReader()) {
			return inModel(JsonParser.parseReader(reader));
		} catch (Exception error) {
			return null;
		}
	}

	static Identifier inModel(JsonElement json) {
		JsonElement model = json;
		for (int depth = 0; depth < DEEPEST_MODEL; depth++) {
			if (model == null || !model.isJsonObject()) return null;
			JsonObject part = model.getAsJsonObject();
			if (isHead(part)) return textureOf(part);
			model = part.get("model");
		}
		return null;
	}

	private static boolean isHead(JsonObject part) {
		if (!part.has("type") || !part.has("texture")) return false;
		return part.get("type").getAsString().replace("minecraft:", "").equals("head");
	}

	private static Identifier textureOf(JsonObject head) {
		Identifier texture = Identifier.tryParse(head.get("texture").getAsString());
		return texture == null ? null : texture.withPath(path -> "textures/entity/" + path + ".png");
	}
}
