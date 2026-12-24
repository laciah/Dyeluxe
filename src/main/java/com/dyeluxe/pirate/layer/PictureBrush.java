package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.texture.Picture;
import com.dyeluxe.pirate.texture.PictureTexture;
import com.dyeluxe.render.Easing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2fStack;

final class PictureBrush {
	private static final float ALMOST_ZERO = 1e-5f;
	private static final int SOLID = 255;

	private PictureBrush() {}

	static void draw(GuiGraphicsExtractor graphics, Picture picture, int colour, double alpha) {
		draw(graphics, picture, colour, alpha, false);
	}

	static void draw(GuiGraphicsExtractor graphics, Picture picture, int colour, double alpha, boolean mirrored) {
		if (picture == null) return;
		double strength = Easing.clamp(alpha);
		int opacity = (int) Math.round(strength * SOLID);
		if (opacity == 0) return;
		if (picture.tint() != null) {
			int red = (int) Math.round(ARGB.red(colour) * strength);
			int green = (int) Math.round(ARGB.green(colour) * strength);
			int blue = (int) Math.round(ARGB.blue(colour) * strength);
			blit(graphics, picture.tint(), ARGB.color(opacity, red, green, blue), mirrored);
		}
		if (picture.white() != null) {
			int seeThroughWhite = ARGB.color(opacity, opacity, opacity, opacity);
			blit(graphics, picture.white(), seeThroughWhite, mirrored);
		}
	}

	private static void blit(GuiGraphicsExtractor graphics, PictureTexture texture, int colour, boolean mirrored) {
		Matrix3x2fStack pose = graphics.pose();
		int width = texture.width();
		int height = texture.height();
		pose.pushMatrix();
		pose.scale(texture.scaleX(), texture.scaleY());
		pose.translate(mirrored ? -(width - texture.originX()) : -texture.originX(), -texture.originY());
		boolean upright = Math.abs(pose.m01) < ALMOST_ZERO && Math.abs(pose.m10) < ALMOST_ZERO;
		if (upright) snapToPixels(graphics, pose);
		graphics.blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, texture.id(), 0, 0, mirrored ? width : 0f, 0f,
				width, height, mirrored ? -width : width, height, width, height, colour);
		pose.popMatrix();
	}

	private static void snapToPixels(GuiGraphicsExtractor graphics, Matrix3x2fStack pose) {
		float guiScale = Minecraft.getInstance().getWindow().getHeight() / (float) graphics.guiHeight();
		pose.m20 = Math.round(pose.m20 * guiScale) / guiScale;
		pose.m21 = Math.round(pose.m21 * guiScale) / guiScale;
	}
}
