package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.DyeHeads;
import com.dyeluxe.gui.draw.HeadPainter;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.Identifier;

final class DyeHeadPainter {
	private static final int WHITE = 0xFFFFFF;

	private final HeadPainter heads;

	DyeHeadPainter(Painter draw) {
		heads = new HeadPainter(draw);
	}

	void draw(String dye, boolean greyedOut, double centreX, double centreY,
			double size, double box, double turn, ScreenRectangle clip) {
		Identifier skin = DyeHeads.skin(dye, greyedOut);
		if (skin == null) return;
		int tint = greyedOut ? Palette.HEAD_GONE & WHITE : WHITE;
		heads.draw(skin, tint, new HeadPainter.Spot(centreX, centreY, size, box), turn, clip);
	}
}
