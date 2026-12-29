package com.dyeluxe.pirate.subject;

import com.dyeluxe.config.Settings;
import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.effect.BlockBreak;
import com.dyeluxe.render.HeadAngle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class DyeHeadPicture implements PopupPicture {
	private final String dyeName;
	private final int dyeColour;
	private final List<BlockBreak.BrokenPiece> pieces = new ArrayList<>();

	DyeHeadPicture(String dyeName, int dyeColour) {
		this.dyeName = dyeName;
		this.dyeColour = dyeColour;
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics, double width, HeadAngle turn, double opacity) {
		Identifier skin = DyeHeads.skin(dyeName, false);
		if (skin != null) CardHead.draw(graphics, skin, width, turn, opacity);
	}

	@Override
	public SoundInstance breakSound() {
		return SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1, Settings.animationLoudness());
	}

	@Override
	public void breakAt(float centreX, float centreY, float cardSize, Random random) {
		float size = CardHead.SIZE * cardSize;
		float left = centreX - size / 2;
		float top = centreY - size / 2;
		BlockBreak.burst(pieces, left, top, size, size, size, false, random);
	}

	@Override
	public void drawPieces(GuiGraphicsExtractor graphics, double ticks) {
		BlockBreak.draw(graphics, pieces, ticks, DyeHeads.faces(dyeName), dyeColour, dyeColour);
	}
}
