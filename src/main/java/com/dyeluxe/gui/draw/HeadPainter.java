package com.dyeluxe.gui.draw;

import com.dyeluxe.render.Head3D;
import com.dyeluxe.render.HeadAngle;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.Identifier;

public final class HeadPainter {
	private static final double PIXELS_ACROSS_ITEM_HEAD = 15.49;
	private static final double HEAD_PIXELS = 8;
	private static final double CORNER_TO_CORNER_PIXELS = HEAD_PIXELS * Math.sqrt(2);
	private static final double HEAD_WIDTH = CORNER_TO_CORNER_PIXELS / PIXELS_ACROSS_ITEM_HEAD;
	private static final double SLOT_PIXELS = 16;
	private static final double SLOT_DRAWING_ROOM = 1.5;

	public record Spot(double centreX, double centreY, double size, double box) {}

	private final Painter draw;

	public HeadPainter(Painter draw) {
		this.draw = draw;
	}

	public void drawInSlot(Identifier skin, int tint, int left, int top, int slotSize) {
		double middle = slotSize / 2.0;
		double size = slotSize * PIXELS_ACROSS_ITEM_HEAD / SLOT_PIXELS;
		Spot slot = new Spot(left + middle, top + middle, size, slotSize * SLOT_DRAWING_ROOM);
		draw(skin, tint, slot, 0, draw.clipped());
	}

	public void draw(Identifier skin, int tint, Spot spot, double turn, ScreenRectangle clip) {
		HeadAngle angle = HeadAngle.INVENTORY.turned(Math.toDegrees(turn));
		var pose = draw.graphics().pose();
		pose.pushMatrix();
		pose.translate((float) spot.centreX(), (float) spot.centreY());
		float size = (float) (spot.size() * HEAD_WIDTH);
		Head3D.draw(draw.graphics(), skin, size, (float) spot.box(), angle, draw.fade(), tint, clip);
		pose.popMatrix();
	}
}
