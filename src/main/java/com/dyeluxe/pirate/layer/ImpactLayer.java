package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.shape.PopupShape;
import com.dyeluxe.pirate.shape.ShapeArea;
import com.dyeluxe.pirate.shape.ShapeBrush;
import com.dyeluxe.pirate.shape.ShapeDetails;
import com.dyeluxe.pirate.timeline.RingMotion;
import com.dyeluxe.pirate.timeline.StageMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.Easing.progress;

final class ImpactLayer {
	private static final TimeSpan RING = new TimeSpan(1.52, 1.95);
	private static final TimeSpan HAZE_FADES_OUT = new TimeSpan(1.59, 1.62);
	private static final double SOFT_OUTER_EDGE = 22;
	private static final TimeSpan FLASH = new TimeSpan(1.46, 1.67);
	private static final TimeSpan FLASH_FADES_OUT = new TimeSpan(1.58, 1.63);

	private ImpactLayer() {}

	static void drawRing(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.cardTime;
		if (!RING.contains(time)) return;
		double outer = RingMotion.outer(time);
		ShapeDetails ring = ShapeDetails.ring(RingMotion.inner(time), outer, 1 - HAZE_FADES_OUT.progress(time));
		ShapeArea area = ShapeArea.around(outer + SOFT_OUTER_EDGE);
		double opacity = frame.fade * RingMotion.strength(time);
		Matrix3x2fStack pose = graphics.pose();
		for (int side : frame.cardSides) {
			pose.pushMatrix();
			pose.translate((float) (side * frame.split), 0);
			ShapeBrush.draw(graphics, PopupShape.RING, frame.colour, opacity, ring, area);
			pose.popMatrix();
		}
	}

	static void drawFlash(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.cardTime;
		if (!FLASH.contains(time)) return;
		double opacity = frame.fade * (1 - FLASH_FADES_OUT.progress(time));
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.scale((float) (StageMotion.flashLength(time) / PopupShape.HALF_FLASH), 1);
		ShapeBrush.draw(graphics, PopupShape.FLASH, frame.colour, opacity);
		pose.popMatrix();
	}
}
