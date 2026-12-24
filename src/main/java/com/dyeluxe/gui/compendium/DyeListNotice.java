package com.dyeluxe.gui.compendium;

import com.dyeluxe.dye.DyeCollection;
import com.dyeluxe.gui.draw.Colours;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.draw.WrappedText;
import com.dyeluxe.gui.widget.WarningBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

final class DyeListNotice {
	private static final int NARROWEST_TEXT = 40;
	private static final int PADDING = 7;
	private static final int RGB_ONLY = 0xFFFFFF;

	private static final Component TEXT = Component.literal("Do ")
			.append(Colours.tinted("/dyes", Palette.WARNING_COMMAND & RGB_ONLY))
			.append(" on SkyBlock and click the orange dye to open the dye list. Dyeluxe reads it to see which dyes you've dropped.");

	private final Painter draw;
	private final WarningBox box;
	private final WrappedText text = new WrappedText();

	DyeListNotice(Painter draw) {
		this.draw = draw;
		box = new WarningBox(draw);
	}

	boolean needed() {
		return !DyeCollection.menuRead();
	}

	private List<FormattedCharSequence> lines(int left, int right) {
		return text.lines(draw, TEXT, Math.max(NARROWEST_TEXT, box.textRoom(left, right) / draw.onePixel()));
	}

	int height(int left, int right) {
		return draw.pixels(PADDING + WarningBox.textHeight(lines(left, right).size()) + PADDING);
	}

	void draw(int left, int top, int right) {
		box.draw(left, top, right, height(left, right), lines(left, right));
	}
}
