package com.dyeluxe.totem;

import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.effect.BlockBreak;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class GlassShatter {
	private static final float HEAD_SIZE = 0.30f * PopItems.PAIR_SIZE;
	private static final float HEAD_OFF_CENTRE = 0.015f;
	private static final double NANOS_PER_SECOND = 1e9;
	private static final int TICKS_PER_SECOND = 20;
	private static final int WHITE = 0xFFFFFF;

	private float leftHeadX;
	private float rightHeadX;
	private float headY;
	private String dye;
	private volatile long startedAt;
	private List<BlockBreak.BrokenPiece> pieces;

	void reset() {
		startedAt = 0;
	}

	void start(String dyeName, float offsetX, float offsetY) {
		if (startedAt != 0) return;
		TotemView view = new TotemView();
		view.moveTo(TotemCurve.PEAK);
		float middle = PopItems.PAIR_SIZE * (view.swayX(offsetX) - HEAD_OFF_CENTRE);
		float apart = PopItems.PAIR_APART * view.scale();
		leftHeadX = middle - apart;
		rightHeadX = middle + apart;
		headY = PopItems.PAIR_SIZE * (HEAD_OFF_CENTRE - view.swayY(offsetY));
		dye = dyeName;
		pieces = null;
		startedAt = System.nanoTime();
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1, 1));
	}

	boolean isFalling() {
		return startedAt != 0 && seconds() <= BlockBreak.LIFE;
	}

	private double seconds() {
		return (System.nanoTime() - startedAt) / NANOS_PER_SECOND;
	}

	void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		if (!isFalling()) return;
		if (pieces == null) pieces = breakBothHeads(graphics);
		int colour = dye == null ? WHITE : DyeLooks.hexOf(dye);
		BlockBreak.draw(graphics, pieces, seconds() * TICKS_PER_SECOND, DyeHeads.faces(dye), colour, 0);
	}

	private List<BlockBreak.BrokenPiece> breakBothHeads(GuiGraphicsExtractor graphics) {
		List<BlockBreak.BrokenPiece> made = new ArrayList<>();
		Random random = new Random();
		breakHead(made, graphics, leftHeadX, random);
		breakHead(made, graphics, rightHeadX, random);
		return made;
	}

	private void breakHead(List<BlockBreak.BrokenPiece> made, GuiGraphicsExtractor graphics, float headX, Random random) {
		float screenHeight = graphics.guiHeight();
		float size = HEAD_SIZE * screenHeight;
		float middleX = graphics.guiWidth() / 2f + headX * screenHeight;
		float middleY = screenHeight / 2 + headY * screenHeight;
		BlockBreak.burst(made, middleX - size / 2, middleY - size / 2, size, size, size, false, random);
	}
}
