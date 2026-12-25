package com.dyeluxe.dungeon.roll;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2fStack;

final class NamePainter {
	private static final double LETTER_SIZE = 8;
	private static final double GAP_BELOW = 120;
	private static final int SOLID = 255;
	private static final int TOO_FAINT = 8;

	private NamePainter() {}

	static void draw(GuiGraphicsExtractor graphics, CaseRoll roll, double time, double scale) {
		int opacity = (int) Math.round(RollTimeline.nameOpacity(time) * SOLID);
		if (opacity < TOO_FAINT) return;
		Font font = Minecraft.getInstance().font;
		int nameWidth = font.width(roll.winnerName());
		int size = letterSize(nameWidth, scale);
		int left = -nameWidth * size / 2;
		int bottom = -TileSize.LENS.onScreen(scale).height() / 2 - (int) Math.round(GAP_BELOW * scale);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(left, bottom - font.lineHeight * size);
		pose.scale(size);
		graphics.text(font, roll.winnerName(), 0, 0, ARGB.color(opacity, roll.winnerColour()), true);
		pose.popMatrix();
	}

	private static int letterSize(int nameWidth, double scale) {
		int widest = 2 * TileSize.STRIP.onScreen(scale).reach();
		int biggestThatFits = widest / Math.max(1, nameWidth);
		return Math.max(1, Math.min(biggestThatFits, (int) Math.round(LETTER_SIZE * scale)));
	}
}
