package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.art.StillPicture;
import com.dyeluxe.pirate.art.WingTrailPainter;
import com.dyeluxe.pirate.timeline.TimeSpan;
import com.dyeluxe.totem.PopMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.Easing.easeOut;
import static com.dyeluxe.render.Easing.progress;

final class WingLayer {
	private static final int LEFT = -1;
	private static final int RIGHT = 1;
	private static final int WING_Y = 180;
	private static final TimeSpan FLY_OUT = new TimeSpan(1.83, 2.15);
	private static final TimeSpan KEEP_DRIFTING = new TimeSpan(2.15, 5.1);
	private static final TimeSpan FADE_IN = new TimeSpan(1.83, 1.9);
	private static final double START_DISTANCE = 220;
	private static final double FLY_DISTANCE = 196;
	private static final double DRIFT_DISTANCE = 49;
	private static final double CLOSER_WHEN_SETTLED = .06;
	private static final double START_SIZE = .6;

	private static final int TRAIL_X = 85;
	private static final int TRAIL_Y = 22;
	private static final TimeSpan BLOCK_FADES_IN = new TimeSpan(1.9, 1.97);
	private static final TimeSpan STREAK_GROWS = new TimeSpan(2.05, 2.35);

	private WingLayer() {}

	static void draw(GuiGraphicsExtractor graphics, PopupFrame frame, TitleLayer title) {
		double time = frame.wingTime;
		if (time <= FLY_OUT.start()) return;
		double arrived = easeOut(FLY_OUT.progress(time));
		double travelled = START_DISTANCE + FLY_DISTANCE * arrived + DRIFT_DISTANCE * KEEP_DRIFTING.progress(time);
		double distance = travelled * (1 - CLOSER_WHEN_SETTLED * frame.settled);
		if (frame.result == PopMode.DOUBLED) distance += title.timesTwoHalfWidth();
		drawSide(graphics, frame, LEFT, distance, arrived);
		drawSide(graphics, frame, RIGHT, distance, arrived);
	}

	private static void drawSide(GuiGraphicsExtractor graphics, PopupFrame frame, int side, double distance, double arrived) {
		double opacity = frame.fade * FADE_IN.progress(frame.wingTime);
		float size = (float) (START_SIZE + (1 - START_SIZE) * arrived);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate((float) (side * distance), WING_Y);
		drawTrail(graphics, frame, side, opacity);
		pose.scale(size, size);
		drawPicture(graphics, frame, side, StillPicture.WING, StillPicture.WING_SMALL, opacity);
		pose.popMatrix();
	}

	private static void drawTrail(GuiGraphicsExtractor graphics, PopupFrame frame, int side, double opacity) {
		double block = BLOCK_FADES_IN.progress(frame.wingTime);
		double streak = easeOut(STREAK_GROWS.progress(frame.wingTime));
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(side * TRAIL_X, TRAIL_Y);
		if (block > 0) drawPicture(graphics, frame, side, StillPicture.BLOCK, StillPicture.BLOCK_SMALL, opacity * block);
		if (streak > 0) {
			float streakStart = (float) (side * WingTrailPainter.STREAK_START);
			pose.translate(streakStart, 0);
			pose.scale((float) streak, 1);
			pose.translate(-streakStart, 0);
			drawPicture(graphics, frame, side, StillPicture.SIDE_STREAK, StillPicture.SIDE_STREAK_SMALL, opacity);
		}
		pose.popMatrix();
	}

	private static void drawPicture(GuiGraphicsExtractor graphics, PopupFrame frame, int side,
			StillPicture big, StillPicture small, double opacity) {
		boolean mirrored = side == LEFT;
		PictureBrush.draw(graphics, frame.pictures.still(frame.small ? small : big), frame.colour, opacity, mirrored);
	}
}
