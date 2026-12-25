package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.shape.PopupShape;
import com.dyeluxe.pirate.shape.ShapeBrush;
import com.dyeluxe.pirate.shape.ShapeDetails;
import com.dyeluxe.pirate.timeline.CardMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import static com.dyeluxe.render.Easing.progress;

final class CardLayer {
	private static final TimeSpan FLYING = new TimeSpan(CardMotion.FLY_STARTS_AT, 1.58);
	private static final TimeSpan FLYING_FADES_IN = new TimeSpan(.15, .33);
	private static final TimeSpan FLYING_FADES_OUT = new TimeSpan(1.54, 1.58);
	private static final TimeSpan SHADOW_FADES_OUT = new TimeSpan(1.49, 1.55);
	private static final double FIRST_OPACITY = .55;
	private static final double KICK_GROWTH = .06;
	private static final TimeSpan LANDED_FADES_IN = new TimeSpan(1.62, 1.67);
	private static final double LANDING_BOUNCE = .5;
	private static final int SHADOW_X = 4;
	private static final int SHADOW_Y = 18;
	private static final int FULL_SHADOW = 1;
	private static final int NOT_GROWN = 1;
	private static final ShapeDetails RESTING = ShapeDetails.card(0, 0, 0);

	private CardLayer() {}

	static void drawFlying(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.cardTime;
		if (!FLYING.contains(time)) return;
		double height = CardMotion.flyY(time);
		double tilt = Math.toRadians(CardMotion.shake(time) + CardMotion.kickTilt(frame.seconds));
		double size = CardMotion.flySize(time) * (1 + KICK_GROWTH * CardMotion.kickPulse(frame.seconds));
		double charge = CardMotion.charge(time);
		double growth = CardMotion.growth(charge);
		ShapeDetails card = ShapeDetails.card(charge, CardMotion.bulge(time), CardMotion.whiteness(time));
		double fadedIn = FIRST_OPACITY + (1 - FIRST_OPACITY) * FLYING_FADES_IN.progress(time);
		double opacity = frame.fade * fadedIn * (1 - FLYING_FADES_OUT.progress(time));
		double shadow = 1 - SHADOW_FADES_OUT.progress(time);
		Matrix3x2fStack pose = graphics.pose();
		for (int side : frame.cardSides) {
			pose.pushMatrix();
			pose.translate((float) (side * frame.split), (float) height);
			pose.rotate((float) tilt);
			pose.scale((float) size, (float) size);
			drawWithShadow(graphics, frame, card, growth, opacity, shadow);
			pose.popMatrix();
		}
	}

	static void drawToken(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.cardTime;
		if (time <= LANDED_FADES_IN.start()) return;
		float size = (float) (1 + LANDING_BOUNCE * (CardMotion.tokenSize(time) - 1));
		double opacity = frame.fade * LANDED_FADES_IN.progress(time);
		Matrix3x2fStack pose = graphics.pose();
		for (int side : frame.cardSides) {
			pose.pushMatrix();
			pose.translate((float) (side * frame.split), 0);
			pose.scale(size, size);
			drawWithShadow(graphics, frame, RESTING, NOT_GROWN, opacity, FULL_SHADOW);
			pose.popMatrix();
		}
	}

	private static void drawWithShadow(GuiGraphicsExtractor graphics, PopupFrame frame, ShapeDetails card,
			double growth, double opacity, double shadow) {
		if (shadow > 0) {
			drawGrown(graphics, frame, PopupShape.SHADOW, RESTING, SHADOW_X, SHADOW_Y, growth, opacity * shadow);
		}
		drawGrown(graphics, frame, PopupShape.CARD, card, 0, 0, growth, opacity);
	}

	private static void drawGrown(GuiGraphicsExtractor graphics, PopupFrame frame, PopupShape shape, ShapeDetails details,
			int moveRight, int moveDown, double growth, double opacity) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(moveRight, moveDown);
		pose.scale((float) growth, (float) growth);
		ShapeBrush.draw(graphics, shape, frame.colour, opacity, details);
		pose.popMatrix();
	}
}
