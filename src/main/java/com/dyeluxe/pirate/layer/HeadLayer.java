package com.dyeluxe.pirate.layer;

import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.pirate.timeline.CardMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import com.dyeluxe.render.Head3D;
import com.dyeluxe.render.HeadAngle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.Easing.easeOut;
import static com.dyeluxe.render.Easing.progress;

final class HeadLayer {
	static final int SIZE = 184;
	private static final int DRAWING_ROOM = 380;
	private static final double YAW_SWAY = 11;
	private static final double YAW_SWAY_SPEED = 1.15;
	private static final double PITCH_SWAY = 5;
	private static final double PITCH_SWAY_SPEED = .85;
	private static final double PITCH_SWAY_START = 1;
	private static final double ROLL_SWAY = 3;
	private static final double ROLL_SWAY_SPEED = .7;
	private static final double BOB = 6;
	private static final double BOB_SPEED = 1.6;
	private static final TimeSpan SPIN_IN = new TimeSpan(CardMotion.LAND_AT, 2.3);
	private static final TimeSpan START_FLOATING = new TimeSpan(2.05, 2.7);
	private static final TimeSpan STOP_FLOATING = new TimeSpan(5.1, 6.0);
	private static final double FULL_TURN = 360;
	private static final double RESTING_YAW = 45;
	private static final double RESTING_PITCH = 28;

	private HeadLayer() {}

	static void draw(GuiGraphicsExtractor graphics, PopupFrame frame, String dyeName) {
		Identifier skin = DyeHeads.skin(dyeName, false);
		double time = frame.cardTime;
		double size = CardMotion.tokenSize(time);
		if (time <= SPIN_IN.start() || size <= 0 || skin == null) return;

		double spinLeft = FULL_TURN * (1 - easeOut(SPIN_IN.progress(time)));
		double floating = START_FLOATING.progress(time) * (1 - easeOut(STOP_FLOATING.progress(time)));
		double floatTime = time - START_FLOATING.start();
		double yaw = RESTING_YAW + spinLeft + floating * YAW_SWAY * Math.sin(floatTime * YAW_SWAY_SPEED);
		double pitch = RESTING_PITCH + floating * PITCH_SWAY * Math.sin(floatTime * PITCH_SWAY_SPEED + PITCH_SWAY_START);
		double roll = floating * ROLL_SWAY * Math.sin(floatTime * ROLL_SWAY_SPEED);
		double upDown = floating * BOB * Math.sin(floatTime * BOB_SPEED);

		HeadAngle angle = new HeadAngle((float) yaw, (float) pitch, (float) roll);
		Matrix3x2fStack pose = graphics.pose();
		for (int side : frame.cardSides) {
			pose.pushMatrix();
			pose.translate((float) (side * frame.split), (float) upDown);
			Head3D.draw(graphics, skin, (float) (SIZE * size), DRAWING_ROOM, angle, frame.fade);
			pose.popMatrix();
		}
	}
}
