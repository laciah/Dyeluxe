package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.render.Look;
import com.dyeluxe.render.Player3D;
import net.minecraft.client.Minecraft;
import org.joml.Vector2f;

final class PlayerPreview {
	private static final double TALLEST = 150;
	private static final double SHARE_OF_ROOM = .66;
	private static final double PLAYER_PIXELS_TALL = 37;
	private static final double PIXELS_BELOW_FEET = 2.5;
	private static final double PIXELS_PER_BLOCK = 16;
	private static final double PLAYER_MODEL_SCALE = 0.9375;
	private static final double EYES_DOWN = .3;

	private final Painter draw;
	private final Pointer pointer;

	PlayerPreview(Painter draw, Pointer pointer) {
		this.draw = draw;
		this.pointer = pointer;
	}

	void draw(DyeEntry dye, int left, int top, int right, int bottom, int roomTop, int roomHeight) {
		double height = Math.min(draw.pixels(TALLEST), roomHeight * SHARE_OF_ROOM);
		double playerTop = roomTop + (roomHeight - height) / 2;
		double playerPixel = height / PLAYER_PIXELS_TALL;
		double guiScale = draw.window().guiScale();
		double centreX = (left + right) / 2.0;
		double feetY = playerTop + height - PIXELS_BELOW_FEET * playerPixel;
		double blockSize = PIXELS_PER_BLOCK * playerPixel / PLAYER_MODEL_SCALE;

		double eyesY = playerTop + height * EYES_DOWN;
		Look look = Look.towards((centreX - pointer.mouseX()) / guiScale, (eyesY - pointer.mouseY()) / guiScale);

		float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		draw.clip(left, top, right, bottom);
		Vector2f feet = draw.graphics().pose().transformPosition((float) centreX, (float) feetY, new Vector2f());
		Player3D.draw(draw.graphics(), dye.colour(), feet, blockSize / guiScale, look, draw.fade(), partial, draw.clipped());
		draw.unclip();
	}
}
