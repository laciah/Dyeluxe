package com.dyeluxe.gui.draw;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;

final class RoundedShapes {
	record Corners(boolean topLeft, boolean topRight, boolean bottomLeft, boolean bottomRight) {
		static final Corners ALL = new Corners(true, true, true, true);
		static final Corners TOP = new Corners(true, true, false, false);
		static final Corners BOTTOM = new Corners(false, false, true, true);
	}

	private RoundedShapes() {}

	static void fill(GuiGraphicsExtractor graphics, ScreenRectangle scissor, int left, int top, int right, int bottom,
			double radius, Corners rounded, int colour) {
		int width = right - left;
		int height = bottom - top;
		if (width <= 0 || height <= 0) return;
		int corner = cornerSize(width, height, radius);
		if (corner == 0) {
			graphics.fill(left, top, right, bottom, colour);
			return;
		}

		ShapeBuilder shape = new ShapeBuilder(corner);
		shape.corners(left, top, right, bottom, rounded);
		int topRowLeft = rounded.topLeft() ? left + corner : left;
		int topRowRight = rounded.topRight() ? right - corner : right;
		int bottomRowLeft = rounded.bottomLeft() ? left + corner : left;
		int bottomRowRight = rounded.bottomRight() ? right - corner : right;
		shape.solid(topRowLeft, top, topRowRight, top + corner);
		shape.solid(left, top + corner, right, bottom - corner);
		shape.solid(bottomRowLeft, bottom - corner, bottomRowRight, bottom);
		shape.draw(graphics, scissor, CornerTextures.round(corner), colour);
	}

	static void fillSlice(GuiGraphicsExtractor graphics, ScreenRectangle scissor, int left, int top, int right, int bottom,
			double radius, int sliceLeft, int sliceRight, int colour) {
		int corner = cornerSize(right - left, bottom - top, radius);
		int leftCornerEnd = left + corner;
		int rightCornerStart = right - corner;
		ShapeBuilder shape = new ShapeBuilder(corner);
		shape.solid(Math.max(leftCornerEnd, sliceLeft), top, Math.min(rightCornerStart, sliceRight), bottom);
		addCornerSlice(shape, left, top, bottom, corner, 0, Math.max(left, sliceLeft), Math.min(leftCornerEnd, sliceRight));
		addCornerSlice(shape, rightCornerStart, top, bottom, corner, CornerTextures.farCorner(corner),
				Math.max(rightCornerStart, sliceLeft), Math.min(right, sliceRight));
		shape.draw(graphics, scissor, CornerTextures.round(corner), colour);
	}

	static void fillTopEdge(GuiGraphicsExtractor graphics, ScreenRectangle scissor, int left, int top, int right,
			int height, int corner, int colour) {
		ShapeBuilder shape = new ShapeBuilder(corner);
		shape.topEdge(left, top, right, Math.min(height, corner));
		shape.draw(graphics, scissor, CornerTextures.round(corner), colour);
	}

	private static void addCornerSlice(ShapeBuilder shape, int cornerLeft, int top, int bottom, int corner,
			int textureLeft, int sliceLeft, int sliceRight) {
		int width = sliceRight - sliceLeft;
		if (width <= 0) return;
		int textureX = textureLeft + sliceLeft - cornerLeft;
		shape.cornerSlice(sliceLeft, top, textureX, 0, width);
		shape.solid(sliceLeft, top + corner, sliceRight, bottom - corner);
		shape.cornerSlice(sliceLeft, bottom - corner, textureX, CornerTextures.farCorner(corner), width);
	}

	static int cornerSize(int width, int height, double radius) {
		int mostWithoutOverlap = Math.min(width, height) / 2;
		return (int) Math.max(0, Math.min(Math.round(radius), mostWithoutOverlap));
	}
}
