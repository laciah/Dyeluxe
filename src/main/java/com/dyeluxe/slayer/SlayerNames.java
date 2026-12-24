package com.dyeluxe.slayer;

import com.dyeluxe.config.Settings;
import com.dyeluxe.render.Easing;
import com.dyeluxe.totem.ItemRow;
import com.dyeluxe.totem.PopMode;
import com.dyeluxe.totem.TotemCurve;
import com.dyeluxe.totem.TotemPop;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

final class SlayerNames {
	private static final float PLATE_OPACITY = 0.25f;
	private static final int SOLID = 255;
	private static final int TOO_FAINT = 8;
	private static final float FADE_IN_TIME = 0.1f;
	private static final float FADE_OUT_TIME = 0.14f;
	private NameLayout layout;

	void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (!Settings.slayerNames() || SlayerDrops.showing().isEmpty()) return;
		if (client.player == null || TotemPop.mode() != PopMode.SMALL) return;
		var activation = client.player.itemActivation();
		if (!activation.isActive()) return;
		float progress = TotemCurve.progress(activation.ticks(), delta.getGameTimeDeltaPartialTick(true));
		int opacity = Math.round(SOLID * visible(progress));
		if (opacity < TOO_FAINT) return;
		int plateColour = ARGB.color(Math.round(opacity * PLATE_OPACITY), 0);
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.scale(1 / (float) client.getWindow().getGuiScale());
		for (NameLayout.Plate plate : layout(client).plates()) {
			drawPlate(graphics, plate, plateColour);
			for (NameLayout.Line line : plate.lines()) drawLine(graphics, client.font, line, opacity);
		}
		pose.popMatrix();
	}

	private NameLayout layout(Minecraft client) {
		ItemRow row = TotemPop.row();
		int width = client.getWindow().getWidth();
		int height = client.getWindow().getHeight();
		if (layout == null || !layout.fits(row, width, height)) {
			layout = new NameLayout(client.font, SlayerDrops.showing(), row, width, height);
		}
		return layout;
	}

	static float visible(float progress) {
		float fadeOutStart = TotemPop.NAME_OUT - FADE_OUT_TIME;
		double shown = Easing.smoothStep(Easing.clamp((progress - TotemPop.NAME_IN) / FADE_IN_TIME));
		double gone = Easing.smoothStep(Easing.clamp((progress - fadeOutStart) / FADE_OUT_TIME));
		return (float) (shown * (1 - gone));
	}

	private static void drawLine(GuiGraphicsExtractor graphics, Font font, NameLayout.Line line, int opacity) {
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(line.left(), line.top());
		pose.scale(line.size());
		graphics.text(font, line.text(), 0, 0, ARGB.color(opacity, line.colour()), true);
		pose.popMatrix();
	}

	private static void drawPlate(GuiGraphicsExtractor graphics, NameLayout.Plate plate, int colour) {
		int width = plate.width();
		int height = plate.height();
		int fade = plate.fade();
		graphics.fill(plate.left() + fade, plate.top(), plate.left() + width - fade, plate.top() + height, colour);
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(plate.left(), plate.top());
		pose.rotate((float) (-Math.PI / 2));
		graphics.fillGradient(-height, 0, 0, fade, 0, colour);
		graphics.fillGradient(-height, width - fade, 0, width, colour, 0);
		pose.popMatrix();
	}
}
