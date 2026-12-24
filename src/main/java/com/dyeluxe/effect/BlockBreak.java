package com.dyeluxe.effect;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Random;

public final class BlockBreak {
	public static final double LIFE = 2.0;
	private static final float MIDDLE = 0.5f;
	private static final float SMALLEST_LIFE_DIVIDER = 0.1f;
	private static final float SMALLEST_SHARE = 0.5f;
	private static final Identifier GLASS_PICTURE = Identifier.withDefaultNamespace("textures/block/white_stained_glass.png");
	private static final int GLASS_PICTURE_SIZE = 16;
	private static final int GLASS_PIECE_SIZE = 4;
	private static final int FACE_SIZE = 8;
	private static final int FACES = 6;
	private static final int HEAD_PIECE_SIZE = 2;
	private static final int PLAIN_GLASS = 0x303030;
	private static final int SOLID = 0xFF000000;
	private static final int SEE_THROUGH = 0xE6000000;
	private static final float SHADE = 0.85f;

	private static final int PIECES_PER_SIDE = 4;
	private static final int CUT_CHOICES = PIECES_PER_SIDE - 1;
	private static final double AIM_SPREAD = 0.4;
	private static final double SPEED = 0.15;
	private static final double SLOW_DOWN = 0.4;
	private static final double UPWARD_PUSH = 0.1;
	private static final float GRAVITY = 0.04f;
	private static final float PIECE_SIZE = 0.2f;
	private static final int SHORTEST_LIFE = 4;

	public record BrokenPiece(PiecePath path, int life, float size, int side, float cutX, float cutY, boolean glass) {}

	private BlockBreak() {}

	public static void burst(List<BrokenPiece> pieces, float left, float top, float width, float height,
			float scale, boolean glass, Random random) {
		for (int column = 0; column < PIECES_PER_SIDE; column++) {
			for (int row = 0; row < PIECES_PER_SIDE; row++) {
				for (int layer = 0; layer < PIECES_PER_SIDE; layer++) {
					float startX = left + howFarAlong(column) * width;
					float startY = top + howFarAlong(row) * height;
					Vec3 fromMiddle = new Vec3(howFarAlong(column) - MIDDLE, MIDDLE - howFarAlong(row), howFarAlong(layer) - MIDDLE);
					PiecePath path = pathOutwards(startX, startY, fromMiddle, scale, random);
					pieces.add(randomPiece(path, scale, glass, random));
				}
			}
		}
	}

	private static float howFarAlong(int piece) {
		return (piece + MIDDLE) / PIECES_PER_SIDE;
	}

	private static PiecePath pathOutwards(float startX, float startY, Vec3 fromMiddle, float scale, Random random) {
		Vec3 aim = fromMiddle.add(randomAim(random), randomAim(random), randomAim(random));
		double speed = (random.nextFloat() + random.nextFloat() + 1) * SPEED * SLOW_DOWN;
		Vec3 push = aim.scale(speed / aim.length());
		return new PiecePath(startX, startY, (float) (push.x * scale), (float) (-(push.y + UPWARD_PUSH) * scale), GRAVITY * scale);
	}

	private static double randomAim(Random random) {
		return (random.nextFloat() * 2 - 1) * AIM_SPREAD;
	}

	private static BrokenPiece randomPiece(PiecePath path, float scale, boolean glass, Random random) {
		int life = (int) (SHORTEST_LIFE / between(SMALLEST_LIFE_DIVIDER, 1, random));
		float size = PIECE_SIZE * between(SMALLEST_SHARE, 1, random) * scale;
		int side = random.nextInt(FACES);
		float cutX = between(0, CUT_CHOICES, random);
		float cutY = between(0, CUT_CHOICES, random);
		return new BrokenPiece(path, life, size, side, cutX, cutY, glass);
	}

	private static float between(float least, float most, Random random) {
		return least + random.nextFloat() * (most - least);
	}

	public static void draw(GuiGraphicsExtractor graphics, List<BrokenPiece> pieces, double ticks,
			int[] headPixels, int fallbackColour, int glassRgb) {
		if (ticks < 0) return;
		int glassColour = SEE_THROUGH | shade(glassRgb == 0 ? PLAIN_GLASS : glassRgb);
		var pose = graphics.pose();
		for (BrokenPiece piece : pieces) {
			if (ticks >= piece.life()) continue;
			float halfSize = piece.size() / 2;
			pose.pushMatrix();
			pose.translate(piece.path().xAt(ticks) - halfSize, piece.path().yAt(ticks) - halfSize);
			if (piece.glass()) drawGlass(graphics, piece, glassColour);
			else drawHead(graphics, piece, headPixels, SOLID | fallbackColour);
			pose.popMatrix();
		}
	}

	private static void drawGlass(GuiGraphicsExtractor graphics, BrokenPiece piece, int colour) {
		float pixel = piece.size() / GLASS_PIECE_SIZE;
		graphics.pose().scale(pixel, pixel);
		graphics.blit(RenderPipelines.GUI_TEXTURED, GLASS_PICTURE, 0, 0,
				piece.cutX() * GLASS_PIECE_SIZE, piece.cutY() * GLASS_PIECE_SIZE,
				GLASS_PIECE_SIZE, GLASS_PIECE_SIZE, GLASS_PIECE_SIZE, GLASS_PIECE_SIZE,
				GLASS_PICTURE_SIZE, GLASS_PICTURE_SIZE, colour);
	}

	private static void drawHead(GuiGraphicsExtractor graphics, BrokenPiece piece, int[] headPixels, int fallbackColour) {
		float pixel = piece.size() / HEAD_PIECE_SIZE;
		graphics.pose().scale(pixel, pixel);
		int left = (int) (piece.cutX() * HEAD_PIECE_SIZE);
		int top = (int) (piece.cutY() * HEAD_PIECE_SIZE);
		for (int pixelY = 0; pixelY < HEAD_PIECE_SIZE; pixelY++) {
			for (int pixelX = 0; pixelX < HEAD_PIECE_SIZE; pixelX++) {
				int colour = headPixels == null ? fallbackColour : headPixels[pixelIndex(piece.side(), left + pixelX, top + pixelY)];
				boolean visible = ARGB.alpha(colour) != 0;
				if (visible) graphics.fill(pixelX, pixelY, pixelX + 1, pixelY + 1, SOLID | shade(colour));
			}
		}
	}

	private static int pixelIndex(int side, int pixelX, int pixelY) {
		return (side * FACE_SIZE + pixelY) * FACE_SIZE + pixelX;
	}

	private static int shade(int rgb) {
		int red = (int) (ARGB.red(rgb) * SHADE);
		int green = (int) (ARGB.green(rgb) * SHADE);
		int blue = (int) (ARGB.blue(rgb) * SHADE);
		return ARGB.color(0, red, green, blue);
	}
}
