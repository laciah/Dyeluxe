package com.dyeluxe.effect;

import java.util.ArrayList;
import java.util.List;

final class ItemPieces {
	private static final int PIECES_ACROSS = 4;
	private static final int STEPS_ACROSS = 16;
	private static final int SAMPLES_ACROSS = 8;
	private static final float SOLID_ENOUGH = 0.6f;

	record Piece(int left, int top, int width, int height) {}

	private ItemPieces() {}

	static List<Piece> cut(int pictureWidth, int pictureHeight, SolidPixel solid) {
		List<Piece> all = new ArrayList<>();
		List<Piece> mostlySolid = new ArrayList<>();
		int width = Math.max(1, pictureWidth / PIECES_ACROSS);
		int height = Math.max(1, pictureHeight / PIECES_ACROSS);
		int stepX = Math.max(1, pictureWidth / STEPS_ACROSS);
		int stepY = Math.max(1, pictureHeight / STEPS_ACROSS);
		for (int left = 0; left + width <= pictureWidth; left += stepX) {
			for (int top = 0; top + height <= pictureHeight; top += stepY) {
				Piece piece = new Piece(left, top, width, height);
				all.add(piece);
				if (isMostlySolid(piece, solid)) mostlySolid.add(piece);
			}
		}
		return mostlySolid.isEmpty() ? all : mostlySolid;
	}

	private static boolean isMostlySolid(Piece piece, SolidPixel solid) {
		int stepX = Math.max(1, piece.width() / SAMPLES_ACROSS);
		int stepY = Math.max(1, piece.height() / SAMPLES_ACROSS);
		int filled = 0;
		int checked = 0;
		for (int pixelX = 0; pixelX < piece.width(); pixelX += stepX) {
			for (int pixelY = 0; pixelY < piece.height(); pixelY += stepY) {
				checked++;
				if (solid.test(piece.left() + pixelX, piece.top() + pixelY)) filled++;
			}
		}
		return filled >= checked * SOLID_ENOUGH;
	}
}
