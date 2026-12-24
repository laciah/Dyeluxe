package com.dyeluxe.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Vector2f;

public final class Player3D {
	private static final double BLOCKS_EACH_SIDE = 1.5;
	private static final double BLOCKS_ABOVE_FEET = 2.4;
	private static final double BLOCKS_BELOW_FEET = 0.6;

	private Player3D() {}

	public static void draw(GuiGraphicsExtractor graphics, int armourColour, Vector2f feet, double blockSize,
			Look look, double opacity, float partial, ScreenRectangle clip) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) return;
		AvatarRenderState dressed = DressedPlayer.of(player, armourColour, partial);
		if (dressed == null) return;
		Entity3D.draw(graphics, dressed, feet, blockSize, look, opacity, roomAround(feet, blockSize), clip);
	}

	private static ScreenRectangle roomAround(Vector2f feet, double blockSize) {
		int halfWidth = (int) Math.ceil(blockSize * BLOCKS_EACH_SIDE);
		int above = (int) Math.ceil(blockSize * BLOCKS_ABOVE_FEET);
		int below = (int) Math.ceil(blockSize * BLOCKS_BELOW_FEET);
		return new ScreenRectangle(Math.round(feet.x) - halfWidth, Math.round(feet.y) - above, 2 * halfWidth, above + below);
	}
}
