package com.dyeluxe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiPredicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

final class ItemBreak {
	private static final int COUNT = 46, GRID = 16, SAMPLES = 8;
	private static final float HEAD = 0.5f, MODEL = 0.8f, FLAT = 0.1f;
	private static final int SKIN = 64, FACE = 8, HAT = 32, SHADE = 0xFFA8A8A8;
	static final int LIFE = 40;

	record Piece(int x, int y, int w, int h) {}

	record Art(Identifier texture, float u, float v, int w, int h, int wide, int tall, boolean hat) {}

	record Bit(Art art, Piece piece, float x, float y, float xd, float yd, float fall, float size, float life) {}

	private ItemBreak() {}

	static List<Piece> pieces(int w, int h, BiPredicate<Integer, Integer> solid) {
		List<Piece> all = new ArrayList<>(), good = new ArrayList<>();
		int tall = Math.max(1, h / 4), across = Math.max(1, w / 4);
		int stepX = Math.max(1, w / GRID), stepY = Math.max(1, h / GRID);
		int skipX = Math.max(1, across / SAMPLES), skipY = Math.max(1, tall / SAMPLES);
		for (int x = 0; x + across <= w; x += stepX) for (int y = 0; y + tall <= h; y += stepY) {
			int filled = 0, seen = 0;
			for (int i = 0; i < across; i += skipX) for (int j = 0; j < tall; j += skipY) {
				seen++;
				if (solid.test(x + i, y + j)) filled++;
			}
			Piece piece = new Piece(x, y, across, tall);
			all.add(piece);
			if (filled >= seen * 0.6f) good.add(piece);
		}
		return good.isEmpty() ? all : good;
	}

	static void burst(List<Bit> out, ItemStack stack, ItemStackRenderState item, float midX, float midY, float unit, Random r) {
		var box = item.getModelBoundingBox();
		Identifier skin = box.getZsize() > FLAT ? skin(stack) : null;
		if (skin != null) {
			float size = HEAD * MODEL * unit;
			spread(out, pieces(FACE, FACE, (x, y) -> true), new Art(skin, FACE, FACE, FACE, FACE, SKIN, SKIN, true), midX, midY, size, size, r);
			return;
		}
		var material = item.pickParticleMaterial(RandomSource.create());
		if (material == null) return;
		var sprite = material.sprite();
		var art = sprite.contents();
		int frame = art.getUniqueFrames().iterator().nextInt();
		float x = midX + (float) (box.minX + box.maxX) / 2 * MODEL * unit, y = midY - (float) (box.minY + box.maxY) / 2 * MODEL * unit;
		int wide = Math.round(art.width() / (sprite.getU1() - sprite.getU0())), tall = Math.round(art.height() / (sprite.getV1() - sprite.getV0()));
		spread(out, pieces(art.width(), art.height(), (px, py) -> !art.isTransparent(frame, px, py)),
				new Art(sprite.atlasLocation(), sprite.getU0() * wide, sprite.getV0() * tall, art.width(), art.height(), wide, tall, false),
				x, y, (float) box.getXsize() * MODEL * unit, (float) box.getYsize() * MODEL * unit, r);
	}

	private static Identifier skin(ItemStack stack) {
		Minecraft client = Minecraft.getInstance();
		var profile = stack.get(DataComponents.PROFILE);
		if (profile != null) return client.playerSkinRenderCache().getOrDefault(profile).playerSkin().body().texturePath();
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model == null) return null;
		var file = client.getResourceManager().getResource(model.withPath(path -> "items/" + path + ".json"));
		if (file.isEmpty()) return null;
		try (var reader = file.get().openAsReader()) {
			return skullTexture(JsonParser.parseReader(reader));
		} catch (Exception e) {
			return null;
		}
	}

	static Identifier skullTexture(JsonElement json) {
		for (int depth = 0; depth < 4 && json != null && json.isJsonObject(); depth++) {
			var part = json.getAsJsonObject();
			if (part.has("type") && part.has("texture") && part.get("type").getAsString().replace("minecraft:", "").equals("head")) {
				Identifier texture = Identifier.tryParse(part.get("texture").getAsString());
				return texture == null ? null : texture.withPath(path -> "textures/entity/" + path + ".png");
			}
			json = part.get("model");
		}
		return null;
	}

	static void spread(List<Bit> out, List<Piece> pieces, Art art, float midX, float midY, float w, float h, Random r) {
		float s = Math.max(w, h);
		for (int i = 0; i < COUNT; i++) {
			Piece p = pieces.get(r.nextInt(pieces.size()));
			float x = (p.x() + p.w() / 2f) / art.w() - 0.5f, y = (p.y() + p.h() / 2f) / art.h() - 0.5f;
			float xd = x + (r.nextFloat() * 2 - 1) * 0.4f, yd = y + (r.nextFloat() * 2 - 1) * 0.4f;
			float speed = (r.nextFloat() + r.nextFloat() + 1) * 0.06f / Math.max(0.35f, (float) Math.hypot(xd, yd));
			out.add(new Bit(art, p, midX + x * w, midY + y * h, xd * speed * s, (yd * speed - 0.1f) * s, 0.04f * s,
					(r.nextFloat() * 0.5f + 0.5f) * 0.2f * s, 4 / (r.nextFloat() * 0.9f + 0.1f)));
		}
	}

	static float[] at(Bit b, double ticks) {
		int n = (int) ticks;
		float f = (float) (ticks - n), x = b.x(), y = b.y(), xd = b.xd(), yd = b.yd(), px = x, py = y;
		for (int i = 0; i <= n; i++) {
			px = x;
			py = y;
			yd += b.fall();
			x += xd;
			y += yd;
			xd *= 0.98f;
			yd *= 0.98f;
		}
		return new float[] {px + (x - px) * f, py + (y - py) * f};
	}

	static void draw(GuiGraphicsExtractor g, List<Bit> bits, double ticks) {
		var pose = g.pose();
		for (Bit b : bits) {
			if (ticks < 0 || ticks >= b.life()) continue;
			float[] at = at(b, ticks);
			pose.pushMatrix();
			pose.translate(at[0] - b.size() / 2, at[1] - b.size() / 2);
			pose.scale(b.size());
			Art art = b.art();
			Piece p = b.piece();
			for (int layer = 0; layer <= (art.hat() ? HAT : 0); layer += HAT) {
				g.blit(RenderPipelines.GUI_TEXTURED, art.texture(), 0, 0, art.u() + p.x() + layer, art.v() + p.y(), 1, 1, p.w(), p.h(), art.wide(), art.tall(), SHADE);
			}
			pose.popMatrix();
		}
	}
}
