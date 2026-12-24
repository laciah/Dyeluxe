package com.dyeluxe.effect;

import com.dyeluxe.effect.ItemPieces.Piece;
import com.dyeluxe.render.SkullTexture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Random;

public final class ItemBreak {
	public static final int LIFE = 40;

	private static final float MIDDLE = 0.5f;
	private static final int PIECES = 46;
	private static final float HEAD_SIZE = 0.5f;
	private static final float ITEM_MODEL_SCALE = 0.8f;
	private static final float FLAT_ITEM_DEPTH = 0.1f;

	private static final int SKIN_SIZE = 64;
	private static final int FACE = 8;
	private static final int HAT_RIGHT_OF_FACE = 32;
	private static final int DARKER = 0xFFA8A8A8;

	private static final float RANDOM_AIM = 0.4f;
	private static final float SPEED = 0.06f;
	private static final float SHORTEST_AIM = 0.35f;
	private static final float UPWARD_KICK = 0.1f;
	private static final float GRAVITY = 0.04f;
	private static final float BIGGEST_PIECE = 0.2f;
	private static final float SMALLEST_SHARE = 0.5f;
	private static final float SHORTEST_LIFE = 4;
	private static final float SMALLEST_LIFE_DIVIDER = 0.1f;

	record Art(Identifier texture, float left, float top, int width, int height,
			int textureWidth, int textureHeight, boolean hat) {}

	record Place(float middleX, float middleY, float width, float height) {}

	public record BrokenPiece(Art art, Piece piece, PiecePath path, float size, float life) {}

	private ItemBreak() {}

	public static void burst(List<BrokenPiece> made, ItemStack stack, ItemStackRenderState item,
			float middleX, float middleY, float scale, Random random) {
		boolean flat = item.getModelBoundingBox().getZsize() <= FLAT_ITEM_DEPTH;
		Identifier skin = flat ? null : SkullTexture.of(stack);
		if (skin != null) burstHead(made, skin, middleX, middleY, scale * ITEM_MODEL_SCALE, random);
		else burstPicture(made, item, middleX, middleY, scale * ITEM_MODEL_SCALE, random);
	}

	private static void burstHead(List<BrokenPiece> made, Identifier skin,
			float middleX, float middleY, float scale, Random random) {
		float size = HEAD_SIZE * scale;
		Art face = new Art(skin, FACE, FACE, FACE, FACE, SKIN_SIZE, SKIN_SIZE, true);
		List<Piece> pieces = ItemPieces.cut(FACE, FACE, (pixelX, pixelY) -> true);
		spread(made, pieces, face, new Place(middleX, middleY, size, size), random);
	}

	private static void burstPicture(List<BrokenPiece> made, ItemStackRenderState item,
			float middleX, float middleY, float scale, Random random) {
		Material.Baked material = item.pickParticleMaterial(RandomSource.create());
		if (material == null) return;
		TextureAtlasSprite sprite = material.sprite();
		SpriteContents picture = sprite.contents();
		int frame = picture.getUniqueFrames().iterator().nextInt();
		List<Piece> pieces = ItemPieces.cut(picture.width(), picture.height(), (pixelX, pixelY) -> !picture.isTransparent(frame, pixelX, pixelY));

		AABB box = item.getModelBoundingBox();
		Place place = new Place(
				middleX + (float) (box.minX + box.maxX) / 2 * scale,
				middleY - (float) (box.minY + box.maxY) / 2 * scale,
				(float) box.getXsize() * scale,
				(float) box.getYsize() * scale);
		spread(made, pieces, artOf(sprite), place, random);
	}

	private static Art artOf(TextureAtlasSprite sprite) {
		int width = sprite.contents().width();
		int height = sprite.contents().height();
		int atlasWidth = Math.round(width / (sprite.getU1() - sprite.getU0()));
		int atlasHeight = Math.round(height / (sprite.getV1() - sprite.getV0()));
		float left = sprite.getU0() * atlasWidth;
		float top = sprite.getV0() * atlasHeight;
		return new Art(sprite.atlasLocation(), left, top, width, height, atlasWidth, atlasHeight, false);
	}

	static void spread(List<BrokenPiece> made, List<Piece> pieces, Art art, Place place, Random random) {
		float scale = Math.max(place.width(), place.height());
		for (int number = 0; number < PIECES; number++) {
			Piece piece = pieces.get(random.nextInt(pieces.size()));
			float size = randomBetween(SMALLEST_SHARE, 1, random) * BIGGEST_PIECE * scale;
			float life = SHORTEST_LIFE / randomBetween(SMALLEST_LIFE_DIVIDER, 1, random);
			made.add(new BrokenPiece(art, piece, path(piece, art, place, scale, random), size, life));
		}
	}

	private static PiecePath path(Piece piece, Art art, Place place, float scale, Random random) {
		float fromMiddleX = (piece.left() + piece.width() / 2f) / art.width() - MIDDLE;
		float fromMiddleY = (piece.top() + piece.height() / 2f) / art.height() - MIDDLE;
		float aimX = fromMiddleX + randomBetween(-RANDOM_AIM, RANDOM_AIM, random);
		float aimY = fromMiddleY + randomBetween(-RANDOM_AIM, RANDOM_AIM, random);
		float aimLength = Math.max(SHORTEST_AIM, (float) Math.hypot(aimX, aimY));
		float speed = (random.nextFloat() + random.nextFloat() + 1) * SPEED / aimLength;
		return new PiecePath(
				place.middleX() + fromMiddleX * place.width(),
				place.middleY() + fromMiddleY * place.height(),
				aimX * speed * scale,
				(aimY * speed - UPWARD_KICK) * scale,
				GRAVITY * scale);
	}

	private static float randomBetween(float from, float to, Random random) {
		return from + random.nextFloat() * (to - from);
	}

	public static void draw(GuiGraphicsExtractor graphics, List<BrokenPiece> pieces, double ticks) {
		if (ticks < 0) return;
		for (BrokenPiece piece : pieces) {
			if (ticks < piece.life()) draw(graphics, piece, ticks);
		}
	}

	private static void draw(GuiGraphicsExtractor graphics, BrokenPiece piece, double ticks) {
		float left = piece.path().xAt(ticks) - piece.size() / 2;
		float top = piece.path().yAt(ticks) - piece.size() / 2;
		graphics.pose().pushMatrix();
		graphics.pose().translate(left, top);
		graphics.pose().scale(piece.size());
		drawPicture(graphics, piece.art(), piece.piece(), 0);
		if (piece.art().hat()) drawPicture(graphics, piece.art(), piece.piece(), HAT_RIGHT_OF_FACE);
		graphics.pose().popMatrix();
	}

	private static void drawPicture(GuiGraphicsExtractor graphics, Art art, Piece piece, int moveRight) {
		float left = art.left() + piece.left() + moveRight;
		float top = art.top() + piece.top();
		graphics.blit(RenderPipelines.GUI_TEXTURED, art.texture(), 0, 0, left, top, 1, 1,
				piece.width(), piece.height(), art.textureWidth(), art.textureHeight(), DARKER);
	}
}
