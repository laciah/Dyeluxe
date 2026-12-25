package com.dyeluxe.pirate.shape;

import com.dyeluxe.mixin.GuiGraphicsExtractorAccessor;
import com.dyeluxe.render.Easing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2f;

public final class ShapeBrush {
	private static final double SPARE_PIXELS = 1;
	private static final int SOLID = 255;

	private ShapeBrush() {}

	public static void draw(GuiGraphicsExtractor graphics, PopupShape shape, int colour, double opacity) {
		draw(graphics, shape, colour, opacity, ShapeDetails.NONE);
	}

	public static void draw(GuiGraphicsExtractor graphics, PopupShape shape, int colour, double opacity, ShapeDetails details) {
		draw(graphics, shape, shape.area(), false, colour, opacity, details);
	}

	public static void draw(GuiGraphicsExtractor graphics, PopupShape shape, int colour, double opacity, ShapeDetails details, ShapeArea area) {
		draw(graphics, shape, area, false, colour, opacity, details);
	}

	public static void drawMirrored(GuiGraphicsExtractor graphics, PopupShape shape, int colour, double opacity) {
		ShapeArea area = shape.area();
		ShapeArea mirrored = new ShapeArea(-area.right(), area.top(), -area.left(), area.bottom());
		draw(graphics, shape, mirrored, true, colour, opacity, ShapeDetails.NONE);
	}

	private static void draw(GuiGraphicsExtractor graphics, PopupShape shape, ShapeArea area, boolean mirrored,
			int colour, double opacity, ShapeDetails details) {
		int alpha = (int) Math.round(Easing.clamp(opacity) * SOLID);
		if (alpha == 0 || !shape.works()) return;
		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		double pixelsPerUnit = Minecraft.getInstance().getWindow().getHeight() / (double) graphics.guiHeight();
		double pixelsAcross = Math.hypot(pose.m00, pose.m01) * pixelsPerUnit;
		double pixelsDown = Math.hypot(pose.m10, pose.m11) * pixelsPerUnit;
		if (pixelsAcross == 0 || pixelsDown == 0) return;
		ShapeArea drawn = area.wider(SPARE_PIXELS / pixelsAcross, SPARE_PIXELS / pixelsDown);
		((GuiGraphicsExtractorAccessor) graphics).dyeluxe$guiRenderState()
				.addGuiElement(ShapeState.of(shape, pose, drawn, mirrored, ARGB.color(alpha, colour), details));
	}
}
