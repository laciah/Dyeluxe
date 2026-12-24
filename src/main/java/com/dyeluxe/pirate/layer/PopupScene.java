package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.texture.PictureSet;
import com.dyeluxe.pirate.timeline.PopupClock;
import com.dyeluxe.totem.PopMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

public final class PopupScene {
	private static final float SCREEN_HEIGHT = 1080f;

	private final String dyeName;
	private final PopupFrame frame;
	private final TitleLayer title;
	private final BrokenCards broken = new BrokenCards();

	public PopupScene(String dyeName, int dyeColour, boolean lootshared) {
		this.dyeName = dyeName;
		frame = new PopupFrame(dyeColour);
		title = new TitleLayer(dyeName, dyeColour, lootshared);
	}

	public void draw(GuiGraphicsExtractor graphics, PictureSet pictures, double seconds, PopMode result) {
		frame.moveTo(seconds, pictures, result);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(graphics.guiWidth() / 2f, 0);
		float pixel = graphics.guiHeight() / SCREEN_HEIGHT;
		pose.scale(pixel, pixel);
		if (result == PopMode.DELETED && seconds >= PopupClock.BREAK) {
			broken.draw(graphics, frame, dyeName);
		} else {
			drawStage(graphics);
		}
		pose.popMatrix();
	}

	private void drawStage(GuiGraphicsExtractor graphics) {
		enterStage(graphics);
		BackdropLayer.drawRays(graphics, frame);
		BackdropLayer.drawBand(graphics, frame);
		title.drawGhost(graphics, frame);
		WingLayer.draw(graphics, frame, title);
		CardLayer.drawFlying(graphics, frame);
		ImpactLayer.drawRing(graphics, frame);
		CardLayer.drawToken(graphics, frame);
		HeadLayer.draw(graphics, frame, dyeName);
		ImpactLayer.drawFlash(graphics, frame);
		BackdropLayer.drawTitleGlow(graphics, frame);
		title.drawFound(graphics, frame);
		title.drawName(graphics, frame);
		graphics.pose().popMatrix();

		ConfettiLayer.draw(graphics, frame);

		enterStage(graphics);
		SparkleLayer.draw(graphics, frame);
		graphics.pose().popMatrix();
	}

	private void enterStage(GuiGraphicsExtractor graphics) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0, (float) frame.centreY);
		pose.scale((float) frame.size, (float) frame.size);
	}
}
