package com.dyeluxe.gui.compendium;

import com.dyeluxe.aura.AuraDot;
import com.dyeluxe.aura.Auras;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.render.Look;
import com.dyeluxe.render.Player3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Vector2f;

import java.util.List;

final class AuraPreview {
	private static final double TALLEST = 150;
	private static final double SHARE_OF_ROOM = .66;
	private static final double PLAYER_PIXELS_TALL = 37;
	private static final double PIXELS_BELOW_FEET = 2.5;
	private static final double PIXELS_PER_BLOCK = 16;
	private static final double PLAYER_MODEL_SCALE = 0.9375;
	private static final double EYES_DOWN = .3;
	private static final double ALWAYS_FITS = .75;
	private static final double EDGE_GAP = .03;
	private static final int SPRITE_SIZE = 16;

	private final Painter draw;
	private final Pointer pointer;
	private double centreX;
	private double feetY;
	private double blockSize;
	private double farthest;
	private double tilt;

	AuraPreview(Painter draw, Pointer pointer) {
		this.draw = draw;
		this.pointer = pointer;
	}

	void draw(DyeEntry dye, int left, int top, int right, int bottom, int roomTop, int roomHeight, boolean isCurrentPage) {
		double height = Math.min(draw.pixels(TALLEST), roomHeight * SHARE_OF_ROOM);
		double playerTop = roomTop + (roomHeight - height) / 2;
		double playerPixel = height / PLAYER_PIXELS_TALL;
		double guiScale = draw.window().guiScale();
		centreX = (left + right) / 2.0;
		feetY = playerTop + height - PIXELS_BELOW_FEET * playerPixel;
		blockSize = PIXELS_PER_BLOCK * playerPixel / PLAYER_MODEL_SCALE;
		farthest = (right - left) / 2.0 / blockSize;

		double eyesY = playerTop + height * EYES_DOWN;
		Look look = Look.towards((centreX - pointer.mouseX()) / guiScale, (eyesY - pointer.mouseY()) / guiScale);
		tilt = look.tilt();

		float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		List<AuraDot> dots = isCurrentPage ? Auras.previewDots(partial) : List.of();
		draw.clip(left, top, right, bottom);
		drawDotsBehindPlayer(dots);
		Vector2f feet = draw.graphics().pose().transformPosition((float) centreX, (float) feetY, new Vector2f());
		Player3D.draw(draw.graphics(), dye.colour(), feet, blockSize / guiScale, look, draw.fade(), partial, draw.clipped());
		drawDotsInFrontOfPlayer(dots);
		draw.unclip();
	}

	private void drawDotsBehindPlayer(List<AuraDot> dots) {
		for (AuraDot dot : dots) {
			if (dot.positionZ() < 0) drawDot(dot);
		}
	}

	private void drawDotsInFrontOfPlayer(List<AuraDot> dots) {
		for (AuraDot dot : dots) {
			if (dot.positionZ() >= 0) drawDot(dot);
		}
	}

	private void drawDot(AuraDot dot) {
		double pulledIn = pullIntoView(dot);
		double sideways = dot.positionX() * pulledIn;
		double up = dot.positionY() * Math.cos(tilt) - dot.positionZ() * pulledIn * Math.sin(tilt);
		double size = 2 * dot.size() * blockSize;
		float scale = (float) (size / SPRITE_SIZE);
		var pose = draw.graphics().pose();
		pose.pushMatrix();
		pose.translate((float) (centreX + sideways * blockSize - size / 2), (float) (feetY - up * blockSize - size / 2));
		pose.scale(scale, scale);
		draw.graphics().blitSprite(RenderPipelines.GUI_TEXTURED, dot.sprite(), 0, 0, SPRITE_SIZE, SPRITE_SIZE, draw.faded(dot.colour()));
		pose.popMatrix();
	}

	private double pullIntoView(AuraDot dot) {
		double distance = Math.hypot(dot.positionX(), dot.positionZ());
		double limit = farthest - dot.size() - EDGE_GAP;
		if (distance <= ALWAYS_FITS || limit <= ALWAYS_FITS) return 1;
		double roomLeft = limit - ALWAYS_FITS;
		double squeezed = ALWAYS_FITS + roomLeft * (1 - Math.exp(-(distance - ALWAYS_FITS) / roomLeft));
		return squeezed / distance;
	}
}
