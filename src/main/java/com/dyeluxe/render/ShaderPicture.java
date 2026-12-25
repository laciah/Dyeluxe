package com.dyeluxe.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2fc;

record ShaderPicture(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose, ScreenRectangle area,
		TextureArea textureArea, int colour, ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {

	record TextureArea(float left, float top, float right, float bottom) {
		static final TextureArea UPSIDE_DOWN = new TextureArea(0, 1, 1, 0);
	}

	static ScreenRectangle between(int left, int top, int right, int bottom) {
		return new ScreenRectangle(left, top, right - left, bottom - top);
	}

	@Override
	public void buildVertices(VertexConsumer vertices) {
		addCorner(vertices, area.left(), area.top(), textureArea.left(), textureArea.top());
		addCorner(vertices, area.left(), area.bottom(), textureArea.left(), textureArea.bottom());
		addCorner(vertices, area.right(), area.bottom(), textureArea.right(), textureArea.bottom());
		addCorner(vertices, area.right(), area.top(), textureArea.right(), textureArea.top());
	}

	private void addCorner(VertexConsumer vertices, int across, int down, float textureAcross, float textureDown) {
		vertices.addVertexWith2DPose(pose, across, down).setUv(textureAcross, textureDown).setColor(colour);
	}
}
