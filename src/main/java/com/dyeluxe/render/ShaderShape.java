package com.dyeluxe.render;

import com.dyeluxe.mixin.GuiGraphicsExtractorAccessor;
import com.dyeluxe.render.ShaderPicture.TextureArea;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;

public final class ShaderShape {
	private static final int SPARE_EDGE = 2;

	private ShaderShape() {}

	public static void draw(GuiGraphicsExtractor graphics, RenderPipeline pipeline, double middleX, int width, int height, int colour) {
		Matrix3x2f pose = new Matrix3x2f(graphics.pose()).translate((float) middleX, 0);
		int right = width / 2 + SPARE_EDGE;
		int bottom = height / 2 + SPARE_EDGE;
		float across = 2f * right / width;
		float down = 2f * bottom / height;
		ScreenRectangle area = ShaderPicture.between(-right, -bottom, right, bottom);
		((GuiGraphicsExtractorAccessor) graphics).dyeluxe$guiRenderState().addGuiElement(new ShaderPicture(pipeline,
				TextureSetup.noTexture(), pose, area, new TextureArea(-across, -down, across, down), colour, null,
				area.transformMaxBounds(pose)));
	}
}
