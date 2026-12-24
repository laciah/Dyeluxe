package com.dyeluxe.gui.compendium;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dye.DyeCollection;
import com.dyeluxe.dye.Dyes;
import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.motion.SwitchMotion;
import com.dyeluxe.gui.widget.SwitchPainter;
import com.dyeluxe.gui.widget.SwitchSize;

import java.util.Objects;

final class CompendiumHeading {
	private static final int TEXT_TOP = 4;
	private static final int GAP_AFTER_TITLE = 4;
	private static final int RIGHT_GAP = 4;
	private static final int GAP_BEFORE_SWITCH = 7;
	private static final int CLICK_EXTRA = 3;
	private static final int CLICK_HEIGHT = 16;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final DyeFilter filter;
	private final DyeSearch dyeSearch;
	private final SwitchPainter switches;
	private final SwitchMotion motion = new SwitchMotion();
	private final HitBox obtainedArea = new HitBox();
	private final Label title = new Label(ChatText.logo("DYES"));
	private final Label obtained = new Label("Obtained");

	private Label count = new Label("");
	private String joiner;
	private int amount = -1;
	private int total;

	CompendiumHeading(Painter draw, Pointer pointer, FrameClock clock, Accent accent, DyeFilter filter, DyeSearch dyeSearch) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.filter = filter;
		this.dyeSearch = dyeSearch;
		switches = new SwitchPainter(draw, accent, SwitchSize.NORMAL);
	}

	void draw(String typed, boolean isCurrentPage) {
		WindowLayout window = draw.window();
		int left = window.pageLeft();
		int top = window.pageTop();
		int textY = top + draw.pixels(TEXT_TOP);
		draw.text(title, left, textY, Palette.WHITE, true);
		draw.text(count(typed), left + draw.width(title) + draw.pixels(GAP_AFTER_TITLE), textY, Palette.COUNT, true);

		int right = window.contentRight() - draw.pixels(RIGHT_GAP);
		int switchX = right - switches.width();
		int labelX = switchX - draw.pixels(GAP_BEFORE_SWITCH) - draw.width(obtained);
		if (isCurrentPage) obtainedArea.set(labelX - draw.pixels(CLICK_EXTRA), top, right, top + draw.pixels(CLICK_HEIGHT));
		draw.text(obtained, labelX, textY, isCurrentPage && pointer.in(obtainedArea) ? Palette.WHITE : Palette.TAB_TEXT_CHOSEN, true);
		switches.draw(switchX, top + draw.pixels(1), motion.follow(filter.obtainedOnly(), isCurrentPage, clock.seconds()), 1);
	}

	private Label count(String typed) {
		if (!typed.isBlank() || filter.active()) return count(dyeSearch.shown(typed).size(), " of ", dyeSearch.size());
		if (!DyeCollection.menuRead()) return count(dyeSearch.size(), null, 0);
		return count(dyeSearch.counts().owned(), "/", Dyes.counted().size());
	}

	private Label count(int newAmount, String newJoiner, int newTotal) {
		if (newAmount != amount || newTotal != total || !Objects.equals(newJoiner, joiner)) {
			amount = newAmount;
			total = newTotal;
			joiner = newJoiner;
			count = new Label(newJoiner == null ? String.valueOf(newAmount) : newAmount + newJoiner + total);
		}
		return count;
	}

	boolean click() {
		if (!pointer.in(obtainedArea)) return false;
		filter.toggleObtained();
		return true;
	}
}
