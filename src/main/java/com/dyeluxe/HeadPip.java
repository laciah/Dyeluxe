package com.dyeluxe;

import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

import com.dyeluxe.mixin.GuiGraphicsExtractorAccessor;
import com.dyeluxe.mixin.PictureInPictureRendererAccessor;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.textures.FilterMode;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

public final class HeadPip {
	private HeadPip() {}

	public record State(Identifier skin, float yaw, float pitch, float roll, float px, float dx, float dy, int alpha, int rgb,
			int x0, int y0, int x1, int y1, ScreenRectangle scissorArea, ScreenRectangle bounds) implements PictureInPictureRenderState {
		@Override
		public float scale() {
			return 1f;
		}
	}

	static int tint(int a, int rgb) {
		return a << 24 | a * (rgb >> 16 & 255) / 255 << 16 | a * (rgb >> 8 & 255) / 255 << 8 | a * (rgb & 255) / 255;
	}

	static void init() {
		PictureInPictureRendererRegistry.register(ctx -> new Renderer(ctx.minecraft()));
	}

	static void draw(GuiGraphicsExtractor g, Identifier skin, float size, float box, float yaw, float pitch, float roll, double alpha) {
		draw(g, skin, size, box, yaw, pitch, roll, alpha, 0xFFFFFF, null);
	}

	static void draw(GuiGraphicsExtractor g, Identifier skin, float size, float box, float yaw, float pitch, float roll, double alpha, int rgb, ScreenRectangle clip) {
		int a = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255);
		if (a == 0 || size <= 0) return;
		Matrix3x2fStack pose = g.pose();
		Vector2f c = pose.transformPosition(0, 0, new Vector2f());
		float k = (float) Math.hypot(pose.m00, pose.m01);
		int half = Math.max(1, Math.round(box * k / 2));
		int x0 = (int) Math.floor(c.x) - half, y0 = (int) Math.floor(c.y) - half;
		float dx = c.x - (x0 + half), dy = c.y - (y0 + half);
		float px = size * k / (0.5f * (float) Math.sqrt(2));
		ScreenRectangle rect = new ScreenRectangle(x0, y0, 2 * half, 2 * half);
		if (clip != null) rect = rect.intersection(clip);
		if (rect == null) return;
		((GuiGraphicsExtractorAccessor) g).dyeluxe$guiRenderState().addPicturesInPictureState(
				new State(skin, yaw, pitch, roll, px, dx, dy, a, rgb, x0, y0, x0 + 2 * half, y0 + 2 * half, clip, rect));
	}

	private record Drawn(Identifier skin, float yaw, float pitch, float roll, float px, float dx, float dy) {
		static Drawn of(State s) {
			return new Drawn(s.skin(), s.yaw(), s.pitch(), s.roll(), s.px(), s.dx(), s.dy());
		}
	}

	static final class Renderer extends PictureInPictureRenderer<State> {
		private Drawn drawn;
		private Model.Simple model;

		Renderer(Minecraft mc) {}

		@Override
		public Class<State> getRenderStateClass() {
			return State.class;
		}

		@Override
		protected String getTextureLabel() {
			return "dyeluxe pirate head";
		}

		@Override
		protected float getTranslateY(int height, int guiScale) {
			return height / 2f;
		}

		@Override
		protected boolean textureIsReadyToBlit(State s) {
			return Drawn.of(s).equals(drawn);
		}

		@Override
		protected void renderToTexture(State s, PoseStack pose, SubmitNodeCollector out) {
			drawn = Drawn.of(s);
			if (model == null) model = new Model.Simple(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_HEAD), RenderTypes::entityTranslucent);
			Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
			pose.translate(s.dx(), s.dy(), 0);
			pose.scale(s.px(), s.px(), s.px());
			pose.rotateDegrees(Axis.ZP, s.roll());
			pose.rotateDegrees(Axis.XP, s.pitch());
			pose.rotateDegrees(Axis.YP, s.yaw());
			pose.translate(0, 0.25f, 0);
			out.submitModel(model, Unit.INSTANCE, pose, s.skin(), 15728880, OverlayTexture.NO_OVERLAY, 0);
		}

		@Override
		protected void blitTexture(State s, GuiRenderState gui) {
			int a = s.alpha();
			gui.addBlitToCurrentLayer(new BlitRenderState(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
					TextureSetup.singleTexture(((PictureInPictureRendererAccessor) (Object) this).dyeluxe$textureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
					s.pose(), s.x0(), s.y0(), s.x1(), s.y1(), 0f, 1f, 1f, 0f, tint(a, s.rgb()), s.scissorArea(), null));
		}
	}
}
