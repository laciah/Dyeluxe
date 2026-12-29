package com.dyeluxe.gui.draw;

import com.dyeluxe.gui.draw.RoundedShape.Piece;
import com.dyeluxe.gui.draw.RoundedShapes.Corners;
import com.dyeluxe.mixin.GuiGraphicsExtractorAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.List;

final class ShapeBuilder {
	private static final int MOST_PIECES = 7;
	private static final float MIDDLE = 0.5f;

	private final List<Piece> pieces = new ArrayList<>(MOST_PIECES);
	private final int corner;
	private final int farCorner;
	private final float textureSize;

	ShapeBuilder(int corner) {
		this.corner = corner;
		farCorner = CornerTextures.farCorner(corner);
		textureSize = CornerTextures.size(corner);
	}

	void corners(int left, int top, int right, int bottom, Corners rounded) {
		int rightCorner = right - corner;
		int bottomCorner = bottom - corner;
		if (rounded.topLeft()) cornerSlice(left, top, 0, 0, corner);
		if (rounded.topRight()) cornerSlice(rightCorner, top, farCorner, 0, corner);
		if (rounded.bottomLeft()) cornerSlice(left, bottomCorner, 0, farCorner, corner);
		if (rounded.bottomRight()) cornerSlice(rightCorner, bottomCorner, farCorner, farCorner, corner);
	}

	void cornerSlice(int left, int top, int textureX, int textureY, int width) {
		cornerPiece(left, top, textureX, textureY, width, corner);
	}

	void topEdge(int left, int top, int right, int height) {
		cornerPiece(left, top, 0, 0, corner, height);
		solid(left + corner, top, right - corner, top + height);
		cornerPiece(right - corner, top, farCorner, 0, corner, height);
	}

	private void cornerPiece(int left, int top, int textureX, int textureY, int width, int height) {
		pieces.add(new Piece(left, top, left + width, top + height, textureX / textureSize, textureY / textureSize,
				(textureX + width) / textureSize, (textureY + height) / textureSize));
	}

	void solid(int left, int top, int right, int bottom) {
		if (right <= left || bottom <= top) return;
		pieces.add(new Piece(left, top, right, bottom, MIDDLE, MIDDLE, MIDDLE, MIDDLE));
	}

	void draw(GuiGraphicsExtractor graphics, ScreenRectangle scissor, Identifier texture, int colour) {
		if (pieces.isEmpty()) return;
		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		ScreenRectangle whole = RoundedShape.wholeArea(pose, pieces);
		ScreenRectangle visible = scissor == null ? whole : scissor.intersection(whole);
		if (visible == null) return;
		var picture = Minecraft.getInstance().getTextureManager().getTexture(texture);
		TextureSetup setup = TextureSetup.singleTexture(picture.getTextureView(), picture.getSampler());
		((GuiGraphicsExtractorAccessor) graphics).dyeluxe$guiRenderState()
				.addGuiElement(new RoundedShape(setup, pose, pieces, colour, scissor, visible));
	}
}
