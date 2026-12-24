package com.dyeluxe.pirate.layer;

import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.effect.BlockBreak;
import com.dyeluxe.pirate.timeline.PopupClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class BrokenCards {
	private static final float CARD_WIDTH = 180;
	private static final float CARD_HEIGHT = 170;
	private static final float HEAD_SIZE = (float) (HeadLayer.SIZE / Math.sqrt(2));
	private static final int TICKS_PER_SECOND = 20;
	private List<BlockBreak.BrokenPiece> pieces;

	void draw(GuiGraphicsExtractor graphics, PopupFrame frame, String dyeName) {
		if (pieces == null) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1, 1));
			pieces = shatter((float) frame.centreY);
		}
		double ticks = (frame.seconds - PopupClock.BREAK) * TICKS_PER_SECOND;
		BlockBreak.draw(graphics, pieces, ticks, DyeHeads.faces(dyeName), frame.colour, frame.colour);
	}

	private static List<BlockBreak.BrokenPiece> shatter(float centreY) {
		List<BlockBreak.BrokenPiece> pieces = new ArrayList<>();
		Random random = new Random();
		shatterCard(pieces, (float) -PopupFrame.CARD_APART, centreY, random);
		shatterCard(pieces, (float) PopupFrame.CARD_APART, centreY, random);
		return pieces;
	}

	private static void shatterCard(List<BlockBreak.BrokenPiece> pieces, float centreX, float centreY, Random random) {
		float cardLeft = centreX - CARD_WIDTH / 2;
		float cardTop = centreY - CARD_HEIGHT / 2;
		BlockBreak.burst(pieces, cardLeft, cardTop, CARD_WIDTH, CARD_HEIGHT, CARD_WIDTH, true, random);
		float headLeft = centreX - HEAD_SIZE / 2;
		float headTop = centreY - HEAD_SIZE / 2;
		BlockBreak.burst(pieces, headLeft, headTop, HEAD_SIZE, HEAD_SIZE, HEAD_SIZE, false, random);
	}
}
