package com.dyeluxe.gui.draw;

import com.dyeluxe.render.Head3D;
import com.dyeluxe.render.HeadAngle;
import net.minecraft.resources.Identifier;

public final class InventoryHead {
	private static final double SLOT_PIXELS = 16;
	private static final double HEAD_PIXELS = 8;
	private static final double PIXELS_BELOW_MIDDLE = 0.46;
	static final double CORNER_TO_CORNER_PIXELS = HEAD_PIXELS * Math.sqrt(2);

	private static final double HEAD_WIDTH = CORNER_TO_CORNER_PIXELS / SLOT_PIXELS;
	private static final double BELOW_MIDDLE = PIXELS_BELOW_MIDDLE / SLOT_PIXELS;
	private static final double DRAWING_ROOM = 1.25;
	private static final int WHITE = 0xFFFFFF;

	private InventoryHead() {}

	public static void draw(Painter draw, Identifier skin, int left, int top, int slotSize) {
		double middle = slotSize / 2.0;
		var pose = draw.graphics().pose();
		pose.pushMatrix();
		pose.translate((float) (left + middle), (float) (top + middle + slotSize * BELOW_MIDDLE));
		Head3D.draw(draw.graphics(), skin, (float) (slotSize * HEAD_WIDTH), (float) (slotSize * DRAWING_ROOM),
				HeadAngle.INVENTORY, draw.fade(), WHITE, draw.clipped());
		pose.popMatrix();
	}
}
