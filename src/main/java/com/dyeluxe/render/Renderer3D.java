package com.dyeluxe.render;

import com.dyeluxe.mixin.GuiGraphicsExtractorAccessor;
import com.dyeluxe.mixin.PictureInPictureRendererAccessor;
import com.dyeluxe.render.ShaderPicture.TextureArea;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.util.ARGB;

abstract class Renderer3D<Picture extends Picture3D> extends PictureInPictureRenderer<Picture> {
	private static final int SOLID = 255;
	private final Class<Picture> stateClass;
	private final String label;

	Renderer3D(Class<Picture> stateClass, String label) {
		this.stateClass = stateClass;
		this.label = label;
	}

	static void add(GuiGraphicsExtractor graphics, Picture3D state) {
		((GuiGraphicsExtractorAccessor) graphics).dyeluxe$guiRenderState().addPicturesInPictureState(state);
	}

	static int opacityOutOf255(double opacity) {
		return (int) Math.round(Easing.clamp(opacity) * SOLID);
	}

	static int tint(int opacity, int rgb) {
		int red = opacity * ARGB.red(rgb) / SOLID;
		int green = opacity * ARGB.green(rgb) / SOLID;
		int blue = opacity * ARGB.blue(rgb) / SOLID;
		return ARGB.color(opacity, red, green, blue);
	}

	static ScreenRectangle visiblePart(int left, int top, int width, int height, ScreenRectangle clip) {
		ScreenRectangle whole = new ScreenRectangle(left, top, width, height);
		return clip == null ? whole : whole.intersection(clip);
	}

	@Override
	public Class<Picture> getRenderStateClass() {
		return stateClass;
	}

	@Override
	protected String getTextureLabel() {
		return label;
	}

	@Override
	protected float getTranslateY(int height, int guiScale) {
		return height / 2f;
	}

	@Override
	protected void blitTexture(Picture state, GuiRenderState gui) {
		var finishedPicture = ((PictureInPictureRendererAccessor) (Object) this).dyeluxe$textureView();
		var sharpPixels = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
		TextureSetup texture = TextureSetup.singleTexture(finishedPicture, sharpPixels);
		ScreenRectangle area = ShaderPicture.between(state.x0(), state.y0(), state.x1(), state.y1());
		gui.addGlyphToCurrentLayer(new ShaderPicture(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, texture, state.pose(), area,
				TextureArea.UPSIDE_DOWN, state.colour(), state.scissorArea(), null));
	}
}
