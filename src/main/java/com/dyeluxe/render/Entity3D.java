package com.dyeluxe.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Quaternionf;
import org.joml.Vector2f;

public final class Entity3D {
	private static final int WHITE = 0xFFFFFF;
	private static final int FACING_YOU = 180;

	private record State(LivingEntityRenderState entity, float tilt, float scale, float offsetX, float offsetY, int colour,
			int x0, int y0, int x1, int y1, ScreenRectangle scissorArea, ScreenRectangle bounds) implements Picture3D {}

	private Entity3D() {}

	public static void init() {
		PictureInPictureRendererRegistry.register(context -> new Renderer());
	}

	public static void draw(GuiGraphicsExtractor graphics, LivingEntityRenderState entity, Vector2f feet, double blockSize,
			Look look, double opacity, ScreenRectangle room, ScreenRectangle clip) {
		int opacityOutOf255 = Renderer3D.opacityOutOf255(opacity);
		if (opacityOutOf255 == 0) return;
		ScreenRectangle visible = Renderer3D.visiblePart(room.left(), room.top(), room.width(), room.height(), clip);
		if (visible == null) return;

		entity.bodyRot = (float) (FACING_YOU - look.turn());
		entity.yRot = (float) -look.turn();
		entity.xRot = (float) look.headPitch();

		float offsetX = (float) ((feet.x - (room.left() + room.right()) / 2.0) / blockSize);
		float offsetY = (float) ((feet.y - (room.top() + room.bottom()) / 2.0) / blockSize);
		int colour = Renderer3D.tint(opacityOutOf255, WHITE);
		Renderer3D.add(graphics, new State(entity, (float) look.tilt(), (float) blockSize, offsetX, offsetY, colour,
				room.left(), room.top(), room.right(), room.bottom(), clip, visible));
	}

	private static final class Renderer extends Renderer3D<State> {
		private static final float HALF_TURN = (float) Math.PI;

		Renderer() {
			super(State.class, "dyeluxe entity preview");
		}

		@Override
		protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
			Minecraft client = Minecraft.getInstance();
			client.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
			Quaternionf tilt = new Quaternionf().rotateX(-state.tilt());
			pose.translate(state.offsetX(), state.offsetY(), 0);
			pose.rotate(new Quaternionf().rotateZ(HALF_TURN).mul(tilt));
			CameraRenderState camera = new CameraRenderState();
			camera.orientation = tilt.conjugate(new Quaternionf()).rotateY(HALF_TURN);
			client.getEntityRenderDispatcher().submit(state.entity(), camera, 0, 0, 0, pose, collector);
		}
	}
}
