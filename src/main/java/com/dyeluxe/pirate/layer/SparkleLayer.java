package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.shape.PopupShape;
import com.dyeluxe.pirate.shape.ShapeBrush;
import com.dyeluxe.pirate.shape.ShapeDetails;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.ColourMix.mix;
import static com.dyeluxe.render.Easing.progress;

final class SparkleLayer {
	private static final TimeSpan GROW_IN = new TimeSpan(1.9, 2.3);
	private static final int SPARKLES = 12;
	private static final double SECONDS_BETWEEN_TWINKLES = 2.2;
	private static final double SMALLEST_VISIBLE = .5;
	private static final double SPREAD_X = 1.25;
	private static final double SPREAD_Y = .85;
	private static final double SPIN_SPEED = .8;
	private static final double SLOWEST_TWINKLE = 1.3;
	private static final double TWINKLE_SPEED_STEP = .25;
	private static final int TWINKLE_SPEEDS = 5;
	private static final int MIX_UP_SPEEDS = 7;
	private static final double TWINKLE_DELAY = .61;
	private static final int SMALLEST_STAR = 5;
	private static final int STAR_SIZE_STEP = 2;
	private static final int STAR_SIZES = 3;
	private static final int NEAREST = 120;
	private static final int EXTRA_DISTANCES = 60;
	private static final int MIX_UP_DISTANCES = 37;
	private static final double GOLDEN_ANGLE = 2.399;
	private static final double FIRST_ANGLE = .4;

	private SparkleLayer() {}

	static void draw(GuiGraphicsExtractor graphics, PopupFrame frame) {
		if (frame.cardTime <= GROW_IN.start()) return;
		for (int number = 0; number < SPARKLES; number++) drawSparkle(graphics, frame, number);
	}

	private static void drawSparkle(GuiGraphicsExtractor graphics, PopupFrame frame, int number) {
		double time = frame.cardTime;
		double twinkleSpeed = SLOWEST_TWINKLE + number * MIX_UP_SPEEDS % TWINKLE_SPEEDS * TWINKLE_SPEED_STEP;
		double twinkle = (time * twinkleSpeed + number * TWINKLE_DELAY) % SECONDS_BETWEEN_TWINKLES;
		boolean restingBetweenTwinkles = twinkle > 1;
		if (restingBetweenTwinkles) return;

		double glow = Math.sin(twinkle * Math.PI) * frame.fade;
		double length = glow * (SMALLEST_STAR + number % STAR_SIZES * STAR_SIZE_STEP) * GROW_IN.progress(time);
		if (length < SMALLEST_VISIBLE) return;

		boolean pureWhite = number % STAR_SIZES == 0;
		int rgb = pureWhite ? PopupFrame.WHITE : mix(frame.lightColour, PopupFrame.WHITE, .5);
		double angle = number * GOLDEN_ANGLE + FIRST_ANGLE;
		double distance = NEAREST + number * MIX_UP_DISTANCES % EXTRA_DISTANCES;
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate((float) (Math.cos(angle) * distance * SPREAD_X), (float) (Math.sin(angle) * distance * SPREAD_Y));
		pose.rotate((float) (time * SPIN_SPEED + number));
		ShapeBrush.draw(graphics, PopupShape.SPARKLE, rgb, glow, ShapeDetails.sparkle(length));
		pose.popMatrix();
	}
}
