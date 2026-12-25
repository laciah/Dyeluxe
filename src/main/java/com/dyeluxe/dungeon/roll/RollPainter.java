package com.dyeluxe.dungeon.roll;

import com.dyeluxe.dungeon.loot.TileColour;
import com.dyeluxe.render.Item3D;
import com.dyeluxe.render.ShaderShape;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class RollPainter {
	private static final double DESIGN_WIDTH = 1920;
	private static final double DESIGN_HEIGHT = 1080;
	private static final double THINNEST = .002;
	private static final int SOLID = 255;
	private static final int WHITE = 0xFFFFFF;

	private static final int LINE_COLOUR = 0xB1AF2D;
	private static final double LINE_WIDTH = 4;

	private final GuiGraphicsExtractor graphics;
	private final CaseRoll roll;
	private final double time;
	private final double scale;
	private final double openness;
	private final double opacity;

	private RollPainter(GuiGraphicsExtractor graphics, CaseRoll roll, double time, double scale) {
		this.graphics = graphics;
		this.roll = roll;
		this.time = time;
		this.scale = scale;
		openness = Math.max(THINNEST, RollTimeline.openness(time));
		opacity = RollTimeline.opacity(time);
	}

	static void draw(GuiGraphicsExtractor graphics, CaseRoll roll, double time) {
		Window window = Minecraft.getInstance().getWindow();
		int middleX = window.getWidth() / 2;
		int middleY = window.getHeight() / 2;
		float onePixel = 1f / window.getGuiScale();
		double scale = Math.min(window.getWidth() / DESIGN_WIDTH, window.getHeight() / DESIGN_HEIGHT);
		RollPainter painter = new RollPainter(graphics, roll, time, scale);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.scale(onePixel);
		pose.translate(middleX, middleY);
		pose.scale(1, (float) painter.openness);
		painter.drawFlash();
		for (TileSize size : TileSize.values()) painter.drawTiles(size);
		painter.drawLine();
		NamePainter.draw(graphics, roll, time, scale);
		pose.popMatrix();
	}

	private static int outOf255(double share) {
		return (int) Math.round(share * SOLID);
	}

	private void drawFlash() {
		int light = outOf255((1 - openness) * opacity);
		if (light == 0) return;
		int width = 2 * TileSize.STRIP.onScreen(scale).reach();
		ShaderShape.draw(graphics, RollPipelines.FLASH, 0, width, (int) (DESIGN_HEIGHT * scale), ARGB.color(light, WHITE));
	}

	private void drawTiles(TileSize size) {
		TileBox box = size.onScreen(scale);
		double underLine = roll.underLine(box, time);
		Map<ItemStack, List<Double>> middles = new LinkedHashMap<>();
		for (RollTile tile : roll.tiles()) middles.putIfAbsent(tile.stack(), new ArrayList<>());
		for (int index = 0; index < CaseRoll.TILES; index++) {
			double left = box.leftOf(index) - underLine;
			if (!box.shows(left)) continue;
			RollTile tile = roll.tiles().get(index);
			double middle = left + box.width() / 2.0;
			ShaderShape.draw(graphics, RollPipelines.tile(size, tile.colour()), middle, box.width(), box.height(),
					ARGB.color(outOf255(opacity), colourOf(tile)));
			middles.get(tile.stack()).add(middle);
		}
		drawItems(size, box, middles);
	}

	private int colourOf(RollTile tile) {
		return tile.colour() == TileColour.RAINBOW ? RainbowSlide.asColour(time) : tile.colour().colour();
	}

	private void drawItems(TileSize size, TileBox box, Map<ItemStack, List<Double>> middles) {
		int opennessAndOpacity = ARGB.color(outOf255(opacity), outOf255(openness), SOLID, SOLID);
		ScreenRectangle wholeScreen = new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight());
		middles.forEach((stack, places) -> Item3D.draw(graphics, RollPipelines.item(size), stack, box.itemSize(),
				size.pictureSize(box), places, -box.itemRise(), opennessAndOpacity, wholeScreen));
	}

	private void drawLine() {
		int width = (int) Math.round(LINE_WIDTH * scale);
		int height = TileSize.LENS.onScreen(scale).height();
		int left = -width / 2;
		graphics.fill(left, -height / 2, left + width, height / 2, ARGB.color(outOf255(opacity), LINE_COLOUR));
	}
}
