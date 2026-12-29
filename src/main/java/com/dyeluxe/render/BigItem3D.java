package com.dyeluxe.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class BigItem3D {
	private static final int WHITE = 0xFFFFFF;

	private record Drawing(Object model, HeadAngle angle, float size, float offsetX, float offsetY) {}

	private record State(Drawing drawing, TrackingItemStackRenderState item, int colour,
			int x0, int y0, int x1, int y1, ScreenRectangle scissorArea, ScreenRectangle bounds) implements Picture3D {
		@Override
		public float scale() {
			return 1f;
		}
	}

	private BigItem3D() {}

	public static void init() {
		PictureInPictureRendererRegistry.register(context -> new Renderer());
	}

	public static TrackingItemStackRenderState look(ItemStack stack) {
		Minecraft client = Minecraft.getInstance();
		TrackingItemStackRenderState item = new TrackingItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.GUI, client.level, null, 0);
		return item;
	}

	public static TrackingItemStackRenderState lookWithoutWorld(Identifier model) {
		Minecraft client = Minecraft.getInstance();
		TrackingItemStackRenderState item = new TrackingItemStackRenderState();
		client.getModelManager().getItemModel(model).update(item, ItemStack.EMPTY, client.getItemModelResolver(),
				ItemDisplayContext.GUI, client.level, null, 0);
		return item;
	}

	public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, float size, float box,
			HeadAngle angle, double opacity) {
		draw(graphics, look(stack), size, box, angle, opacity, WHITE, null);
	}

	public static void draw(GuiGraphicsExtractor graphics, TrackingItemStackRenderState item, float size, float box,
			HeadAngle angle, double opacity, int rgb, ScreenRectangle clip) {
		int opacityOutOf255 = Renderer3D.opacityOutOf255(opacity);
		if (opacityOutOf255 == 0 || size <= 0) return;
		Place3D place = Place3D.around(graphics, box, clip);
		if (place == null) return;
		Drawing drawing = new Drawing(item.getModelIdentity(), angle, size * place.zoom(),
				place.offsetX(), place.offsetY());
		int colour = Renderer3D.tint(opacityOutOf255, rgb);
		Renderer3D.add(graphics, new State(drawing, item, colour,
				place.left(), place.top(), place.right(), place.bottom(), clip, place.visible()));
	}

	private static final class Renderer extends Renderer3D<State> {
		private Drawing lastDrawn;

		Renderer() {
			super(State.class, "dyeluxe pirate item");
		}

		@Override
		protected boolean textureIsReadyToBlit(State state) {
			return !state.item().isAnimated() && state.drawing().equals(lastDrawn);
		}

		@Override
		protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
			Drawing drawing = state.drawing();
			lastDrawn = drawing;
			Lighting.Entry light = state.item().usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT;
			Minecraft.getInstance().gameRenderer.lighting().setupFor(light);
			pose.translate(drawing.offsetX(), drawing.offsetY(), 0);
			pose.scale(drawing.size(), -drawing.size(), -drawing.size());
			pose.rotateDegrees(Axis.ZP, drawing.angle().roll());
			pose.rotateDegrees(Axis.XP, drawing.angle().pitch());
			pose.rotateDegrees(Axis.YP, drawing.angle().yaw());
			state.item().submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		}
	}
}
