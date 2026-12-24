package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.art.FlashPainter;
import com.dyeluxe.pirate.art.StillPicture;
import com.dyeluxe.pirate.texture.Picture;
import com.dyeluxe.pirate.timeline.RingMotion;
import com.dyeluxe.pirate.timeline.StageMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.Easing.progress;

final class ImpactLayer {
	private static final int QUARTERS = 4;
	private static final double QUARTER_TURN = Math.PI / 2;
	private static final TimeSpan RING = new TimeSpan(1.52, 1.95);
	private static final TimeSpan FLASH = new TimeSpan(1.46, 1.67);
	private static final TimeSpan FLASH_FADES_OUT = new TimeSpan(1.58, 1.63);

	private ImpactLayer() {}

	static void drawRing(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.cardTime;
		if (!RING.contains(time)) return;
		int pictureNumber = RingMotion.pictureAt(time);
		Picture ring = frame.pictures.ring(pictureNumber);
		float size = (float) RingMotion.sizeAt(time, pictureNumber);
		double opacity = frame.fade * RingMotion.strengthAt(time, pictureNumber);
		if (ring == null || size <= 0 || opacity <= 0) return;
		Matrix3x2fStack pose = graphics.pose();
		for (int side : frame.cardSides) {
			for (int quarter = 0; quarter < QUARTERS; quarter++) {
				pose.pushMatrix();
				pose.translate((float) (side * frame.split), 0);
				pose.rotate((float) (quarter * QUARTER_TURN));
				pose.scale(size, size);
				PictureBrush.draw(graphics, ring, frame.colour, opacity);
				pose.popMatrix();
			}
		}
	}

	static void drawFlash(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.cardTime;
		if (!FLASH.contains(time)) return;
		double opacity = frame.fade * (1 - FLASH_FADES_OUT.progress(time));
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.scale((float) (StageMotion.flashLength(time) / FlashPainter.HALF_LENGTH), 1);
		PictureBrush.draw(graphics, frame.pictures.still(StillPicture.MID_STREAK), frame.colour, opacity);
		pose.popMatrix();
	}
}
