package com.dyeluxe.gui.draw;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class RoundedShapes {
	record Corners(boolean topLeft, boolean topRight, boolean bottomLeft, boolean bottomRight) {
		static final Corners ALL = new Corners(true, true, true, true);
		static final Corners TOP = new Corners(true, true, false, false);
		static final Corners BOTTOM = new Corners(false, false, true, true);
	}

	private RoundedShapes() {}

	static void fill(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom,
			double radius, Corners rounded, int colour) {
		int width = right - left;
		int height = bottom - top;
		if (width <= 0 || height <= 0) return;
		int corner = cornerSize(width, height, radius);
		if (corner == 0) {
			graphics.fill(left, top, right, bottom, colour);
			return;
		}

		drawCorners(graphics, CornerTextures.round(corner), left, top, right, bottom, corner, rounded, colour);
		int topRowLeft = rounded.topLeft() ? left + corner : left;
		int topRowRight = rounded.topRight() ? right - corner : right;
		int bottomRowLeft = rounded.bottomLeft() ? left + corner : left;
		int bottomRowRight = rounded.bottomRight() ? right - corner : right;
		fillIfAny(graphics, topRowLeft, top, topRowRight, top + corner, colour);
		fillIfAny(graphics, left, top + corner, right, bottom - corner, colour);
		fillIfAny(graphics, bottomRowLeft, bottom - corner, bottomRowRight, bottom, colour);
	}

	static void fillSlice(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom,
			double radius, int sliceLeft, int sliceRight, int colour) {
		int corner = cornerSize(right - left, bottom - top, radius);
		int leftCornerEnd = left + corner;
		int rightCornerStart = right - corner;
		fillIfAny(graphics, Math.max(leftCornerEnd, sliceLeft), top, Math.min(rightCornerStart, sliceRight), bottom, colour);
		drawCornerSlice(graphics, left, top, bottom, corner, 0, Math.max(left, sliceLeft), Math.min(leftCornerEnd, sliceRight), colour);
		drawCornerSlice(graphics, rightCornerStart, top, bottom, corner, corner,
				Math.max(rightCornerStart, sliceLeft), Math.min(right, sliceRight), colour);
	}

	private static void drawCornerSlice(GuiGraphicsExtractor graphics, int cornerLeft, int top, int bottom, int corner,
			int textureLeft, int sliceLeft, int sliceRight, int colour) {
		int width = sliceRight - sliceLeft;
		if (width <= 0) return;
		Identifier texture = CornerTextures.round(corner);
		int textureX = textureLeft + sliceLeft - cornerLeft;
		int textureSize = 2 * corner;
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, sliceLeft, top, textureX, 0,
				width, corner, width, corner, textureSize, textureSize, colour);
		fillIfAny(graphics, sliceLeft, top + corner, sliceRight, bottom - corner, colour);
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, sliceLeft, bottom - corner, textureX, corner,
				width, corner, width, corner, textureSize, textureSize, colour);
	}

	static int cornerSize(int width, int height, double radius) {
		int mostWithoutOverlap = Math.min(width, height) / 2;
		return (int) Math.max(0, Math.min(Math.round(radius), mostWithoutOverlap));
	}

	private static void fillIfAny(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int colour) {
		if (right > left && bottom > top) graphics.fill(left, top, right, bottom, colour);
	}

	static void drawCorners(GuiGraphicsExtractor graphics, Identifier texture, int left, int top, int right, int bottom,
			int corner, Corners rounded, int colour) {
		int rightCorner = right - corner;
		int bottomCorner = bottom - corner;
		if (rounded.topLeft()) drawCorner(graphics, texture, left, top, 0, 0, corner, colour);
		if (rounded.topRight()) drawCorner(graphics, texture, rightCorner, top, corner, 0, corner, colour);
		if (rounded.bottomLeft()) drawCorner(graphics, texture, left, bottomCorner, 0, corner, corner, colour);
		if (rounded.bottomRight()) drawCorner(graphics, texture, rightCorner, bottomCorner, corner, corner, corner, colour);
	}

	private static void drawCorner(GuiGraphicsExtractor graphics, Identifier texture, int left, int top,
			int textureX, int textureY, int corner, int colour) {
		int textureSize = 2 * corner;
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left, top, textureX, textureY,
				corner, corner, corner, corner, textureSize, textureSize, colour);
	}
}
