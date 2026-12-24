package com.dyeluxe.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Unit;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public final class Head3D {
	private static final float CORNER_TO_CORNER = 0.5f * (float) Math.sqrt(2);
	private static final float HALF_HEAD_HEIGHT = 0.25f;
	private static final int WHITE = 0xFFFFFF;

	private record Head(Identifier skin, HeadAngle angle, float size, float offsetX, float offsetY) {}

	private record State(Head head, int colour, int x0, int y0, int x1, int y1,
			ScreenRectangle scissorArea, ScreenRectangle bounds) implements Picture3D {
		@Override
		public float scale() {
			return 1f;
		}
	}

	private Head3D() {}

	public static void init() {
		PictureInPictureRendererRegistry.register(context -> new Renderer());
	}

	public static void draw(GuiGraphicsExtractor graphics, Identifier skin, float size, float box,
			HeadAngle angle, double opacity) {
		draw(graphics, skin, size, box, angle, opacity, WHITE, null);
	}

	public static void draw(GuiGraphicsExtractor graphics, Identifier skin, float size, float box,
			HeadAngle angle, double opacity, int rgb, ScreenRectangle clip) {
		int opacityOutOf255 = Renderer3D.opacityOutOf255(opacity);
		if (opacityOutOf255 == 0 || size <= 0) return;
		Matrix3x2fStack pose = graphics.pose();
		Vector2f centre = pose.transformPosition(0, 0, new Vector2f());
		float zoom = (float) Math.hypot(pose.m00, pose.m01);
		int halfBox = Math.max(1, Math.round(box * zoom / 2));
		int left = (int) Math.floor(centre.x) - halfBox;
		int top = (int) Math.floor(centre.y) - halfBox;
		int right = left + 2 * halfBox;
		int bottom = top + 2 * halfBox;
		ScreenRectangle visible = Renderer3D.visiblePart(left, top, 2 * halfBox, 2 * halfBox, clip);
		if (visible == null) return;
		float headSize = size * zoom / CORNER_TO_CORNER;
		Head head = new Head(skin, angle, headSize, centre.x - (left + halfBox), centre.y - (top + halfBox));
		int colour = Renderer3D.tint(opacityOutOf255, rgb);
		Renderer3D.add(graphics, new State(head, colour, left, top, right, bottom, clip, visible));
	}

	private static final class Renderer extends Renderer3D<State> {
		private Head lastDrawn;
		private Model.Simple model;

		Renderer() {
			super(State.class, "dyeluxe pirate head");
		}

		@Override
		protected boolean textureIsReadyToBlit(State state) {
			return state.head().equals(lastDrawn);
		}

		@Override
		protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
			Minecraft client = Minecraft.getInstance();
			Head head = state.head();
			lastDrawn = head;
			if (model == null) {
				ModelPart head3D = client.getEntityModels().bakeLayer(ModelLayers.PLAYER_HEAD);
				model = new Model.Simple(head3D, RenderTypes::entityTranslucent);
			}
			client.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
			pose.translate(head.offsetX(), head.offsetY(), 0);
			pose.scale(head.size(), head.size(), head.size());
			pose.rotateDegrees(Axis.ZP, head.angle().roll());
			pose.rotateDegrees(Axis.XP, head.angle().pitch());
			pose.rotateDegrees(Axis.YP, head.angle().yaw());
			pose.translate(0, HALF_HEAD_HEIGHT, 0);
			collector.submitModel(model, Unit.INSTANCE, pose, head.skin(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		}
	}
}
