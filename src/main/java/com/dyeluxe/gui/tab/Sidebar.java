package com.dyeluxe.gui.tab;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;
import com.dyeluxe.gui.motion.OpeningAnimation;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Predicate;

public final class Sidebar {
	private static final List<Component> GROUPS = List.of(
			Component.literal("Dyes"), Component.literal("Combat"), Component.literal("Other"));
	private static final int CORNER_RADIUS = 4;
	private static final int BAR_LEFT = 3;
	private static final int BAR_WIDTH = 2;
	private static final int BAR_HEIGHT = 10;
	private static final int LABEL_LEFT = 6;
	private static final int ICON_LEFT = 8;
	private static final int GAP_AFTER_ICON = 6;
	private static final int WARNING_RIGHT = 8;
	private static final int SPLIT_ABOVE_SETTINGS = 4;
	private static final int SPLIT_SIDE_GAP = 10;

	private final Painter draw;
	private final Pointer pointer;
	private final OpeningAnimation opening;
	private final Accent accent;
	private final Predicate<Tab> warns;
	private final SidebarLayout layout;
	private final TabIcons icons;
	private final Label warningMark = new Label("!");

	public Sidebar(Painter draw, Pointer pointer, OpeningAnimation opening, Accent accent, Predicate<Tab> warns) {
		this.draw = draw;
		this.pointer = pointer;
		this.opening = opening;
		this.accent = accent;
		this.warns = warns;
		layout = new SidebarLayout(draw.window());
		icons = new TabIcons(draw);
	}

	public Tab underPointer() {
		return layout.at(pointer);
	}

	public void draw(Tab current, boolean canHover) {
		Tab hovered = canHover ? underPointer() : null;
		if (hovered != null && hovered != current) drawHoverBackground(hovered);
		drawChosenBackground(current);
		for (int group = 0; group < GROUPS.size(); group++) drawGroupLabel(group);
		drawLineAboveSettings();
		for (Tab tab : Tab.ALL) drawTab(tab, tab == current, tab == hovered);
	}

	private void drawHoverBackground(Tab tab) {
		if (!draw.beginSlideIn(opening.tab(tab.ordinal()))) return;
		drawBackground(tab, Palette.TAB_HOVER);
		draw.endSlideIn();
	}

	private void drawChosenBackground(Tab tab) {
		if (!draw.beginSlideIn(opening.tab(tab.ordinal()))) return;
		drawBackground(tab, Palette.TAB_CHOSEN);
		int barLeft = layout.left() + draw.pixels(BAR_LEFT);
		int barRight = layout.left() + draw.pixels(BAR_LEFT + BAR_WIDTH);
		int aboveBar = (layout.height(tab) - BAR_HEIGHT) / 2;
		int barTop = layout.top(tab) + draw.pixels(aboveBar);
		int barBottom = layout.top(tab) + draw.pixels(aboveBar + BAR_HEIGHT);
		draw.round(barLeft, barTop, barRight, barBottom, draw.pixels(1), accent.bright());
		draw.endSlideIn();
	}

	private void drawBackground(Tab tab, int colour) {
		int top = layout.top(tab);
		int bottom = top + draw.pixels(layout.height(tab));
		draw.round(layout.left(), top, layout.right(), bottom, draw.pixels(CORNER_RADIUS), colour);
	}

	private void drawGroupLabel(int group) {
		if (!draw.beginSlideIn(opening.tab(group * SidebarLayout.TABS_PER_GROUP))) return;
		int left = layout.left() + draw.pixels(LABEL_LEFT);
		draw.text(GROUPS.get(group), left, layout.labelTop(group), Palette.COUNT, true);
		draw.endSlideIn();
	}

	private void drawLineAboveSettings() {
		if (!draw.beginSlideIn(opening.tab(Tab.SETTINGS.ordinal()))) return;
		int windowLeft = draw.window().left();
		int left = windowLeft + draw.pixels(SPLIT_SIDE_GAP);
		int right = windowLeft + draw.pixels(WindowLayout.SIDEBAR_WIDTH - SPLIT_SIDE_GAP);
		int lineTop = layout.top(Tab.SETTINGS) - draw.pixels(SPLIT_ABOVE_SETTINGS);
		draw.fill(left, lineTop, right, lineTop + draw.pixels(1), Palette.SIDEBAR_SPLIT);
		draw.endSlideIn();
	}

	private void drawTab(Tab tab, boolean current, boolean hovered) {
		if (!draw.beginSlideIn(opening.tab(tab.ordinal()))) return;
		int top = layout.top(tab);
		int height = layout.height(tab);
		int iconLeft = layout.left() + draw.pixels(ICON_LEFT);
		int iconTop = top + draw.pixels((height - TabIcons.SIZE) / 2);
		int textLeft = layout.left() + draw.pixels(ICON_LEFT + TabIcons.SIZE + GAP_AFTER_ICON);
		int textTop = top + draw.pixels((height - Painter.TEXT_HEIGHT) / 2);
		icons.draw(tab, iconLeft, iconTop, current || hovered);
		draw.text(tab.label, textLeft, textTop, textColour(current, hovered), true);
		if (warns.test(tab)) {
			int markLeft = layout.right() - draw.pixels(WARNING_RIGHT) - draw.width(warningMark);
			draw.text(warningMark, markLeft, textTop, Palette.WARNING_BAR, true);
		}
		draw.endSlideIn();
	}

	private static int textColour(boolean current, boolean hovered) {
		if (current) return Palette.TAB_TEXT_CHOSEN;
		return hovered ? Palette.TAB_TEXT_HOVER : Palette.TAB_TEXT;
	}
}
