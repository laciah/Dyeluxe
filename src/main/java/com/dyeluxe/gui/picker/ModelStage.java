package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.render.Entity3D;
import com.dyeluxe.render.Look;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.joml.Vector2f;

final class ModelStage {
	private static final double SHARE_OF_ROOM = 0.92;
	private static final double EYES_DOWN = 0.32;
	private static final double MODEL_PIXELS_PER_BLOCK = 16;
	private static final double NANOS_PER_TICK = 5e7;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private long openedAt;

	ModelStage(Painter draw, Pointer pointer, FrameClock clock) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
	}

	float age() {
		if (openedAt == 0) openedAt = clock.now();
		return (float) ((clock.now() - openedAt) / NANOS_PER_TICK);
	}

	void draw(LivingEntityRenderState model, ModelSize size, int left, int top, int right, int bottom) {
		int width = right - left;
		int height = bottom - top;
		double modelPixel = Math.min(height / size.height(), width / size.width()) * SHARE_OF_ROOM;
		double centreX = (left + right) / 2.0;
		double feetY = (top + bottom) / 2.0 + size.middleAboveFeet() * modelPixel;
		double guiScale = draw.window().guiScale();
		double eyesY = top + height * EYES_DOWN;
		Look look = Look.towards((centreX - pointer.mouseX()) / guiScale, (eyesY - pointer.mouseY()) / guiScale);

		draw.clip(left, top, right, bottom);
		ScreenRectangle room = draw.clipped();
		Vector2f feet = draw.graphics().pose().transformPosition((float) centreX, (float) feetY, new Vector2f());
		double blockSize = modelPixel * MODEL_PIXELS_PER_BLOCK / guiScale;
		Entity3D.draw(draw.graphics(), model, feet, blockSize, look, draw.fade(), room, room);
		draw.unclip();
	}
}
