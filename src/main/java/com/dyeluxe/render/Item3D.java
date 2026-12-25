package com.dyeluxe.render;

import com.dyeluxe.mixin.PictureInPictureRendererAccessor;
import com.dyeluxe.render.ShaderPicture.TextureArea;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;

import java.util.List;

public final class Item3D {
	private static final int SPARE_EDGE = 5;
	private static final double SKULL_GROWTH = 1.15;

	private record State(TrackingItemStackRenderState item, float scale, int half, int colour, List<Matrix3x2f> places,
			RenderPipeline pipeline, ScreenRectangle bounds) implements Picture3D {
		@Override
		public int x0() {
			return -half;
		}

		@Override
		public int y0() {
			return -half;
		}

		@Override
		public int x1() {
			return half;
		}

		@Override
		public int y1() {
			return half;
		}

		@Override
		public ScreenRectangle scissorArea() {
			return null;
		}
	}

	private Item3D() {}

	public static void init() {
		PictureInPictureRendererRegistry.register(context -> new Renderer());
	}

	public static void draw(GuiGraphicsExtractor graphics, RenderPipeline pipeline, ItemStack stack, double size,
			double pictureSize, List<Double> middles, double middleY, int colour, ScreenRectangle bounds) {
		Minecraft client = Minecraft.getInstance();
		TrackingItemStackRenderState item = new TrackingItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.GUI, client.level, null, 0);
		double growth = item.usesBlockLight() ? SKULL_GROWTH : 1;
		float detailedSize = (float) (pictureSize * growth * graphics.pose().m00);
		int half = (int) Math.ceil(detailedSize / 2) + SPARE_EDGE;
		List<Matrix3x2f> places = middles.stream().map(middleX -> new Matrix3x2f(graphics.pose())
				.translate(middleX.floatValue(), (float) middleY).scale((float) (size * growth / detailedSize))).toList();
		Renderer3D.add(graphics, new State(item, detailedSize, half, colour, places, pipeline, bounds));
	}

	private static final class Renderer extends Renderer3D<State> {
		private Object lastDrawn;
		private float lastScale;

		Renderer() {
			super(State.class, "dyeluxe item");
		}

		@Override
		protected boolean textureIsReadyToBlit(State state) {
			boolean sameItem = state.scale() == lastScale && state.item().getModelIdentity().equals(lastDrawn);
			return sameItem && (state.places().isEmpty() || !state.item().isAnimated());
		}

		@Override
		protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
			TrackingItemStackRenderState item = state.item();
			lastDrawn = item.getModelIdentity();
			lastScale = state.scale();
			Lighting.Entry light = item.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT;
			Minecraft.getInstance().gameRenderer.lighting().setupFor(light);
			pose.scale(1, -1, -1);
			item.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		}

		@Override
		protected void blitTexture(State state, GuiRenderState gui) {
			var finishedPicture = ((PictureInPictureRendererAccessor) (Object) this).dyeluxe$textureView();
			var smoothPixels = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
			TextureSetup texture = TextureSetup.singleTexture(finishedPicture, smoothPixels);
			ScreenRectangle area = ShaderPicture.between(state.x0(), state.y0(), state.x1(), state.y1());
			for (Matrix3x2f place : state.places()) {
				gui.addGlyphToCurrentLayer(new ShaderPicture(state.pipeline(), texture, place, area,
						TextureArea.UPSIDE_DOWN, state.colour(), null, null));
			}
		}
	}
}
