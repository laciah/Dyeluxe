package com.dyeluxe.gui.tab;

import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.layout.WindowLayout;

final class SidebarLayout {
	private record Spacing(int top, int label, int labelAboveTab, int betweenGroups, int betweenTabs) {}

	private static final int TOP_GAP = 6;
	private static final int LABEL_ROOM = 14;
	private static final int LABEL_ABOVE_TAB = 12;
	private static final int GROUP_GAP = 5;
	private static final int TAB_GAP = 2;
	private static final int TIGHT_TOP_GAP = 4;
	private static final int TIGHT_LABEL_ROOM = 12;
	private static final int TIGHT_LABEL_ABOVE_TAB = 10;
	private static final int TIGHT_GROUP_GAP = 2;
	private static final int TIGHT_TAB_GAP = 1;
	private static final Spacing NORMAL = new Spacing(TOP_GAP, LABEL_ROOM, LABEL_ABOVE_TAB, GROUP_GAP, TAB_GAP);
	private static final Spacing TIGHT = new Spacing(
			TIGHT_TOP_GAP, TIGHT_LABEL_ROOM, TIGHT_LABEL_ABOVE_TAB, TIGHT_GROUP_GAP, TIGHT_TAB_GAP);
	private static final int TIGHT_BELOW = 190;
	private static final int TIGHT_ROOM_BESIDES_TABS = 52;
	private static final int TABS_ABOVE_SETTINGS = 5;
	static final int TABS_PER_GROUP = 2;
	private static final int TAB_HEIGHT = 24;
	private static final int SMALLEST_TAB_HEIGHT = 16;
	private static final int SIDE_GAP = 5;
	private static final int SETTINGS_BOTTOM = 6;
	private static final int SETTINGS_ROOM = TAB_HEIGHT + 10;

	private final WindowLayout window;

	SidebarLayout(WindowLayout window) {
		this.window = window;
	}

	private static Spacing spacing(int room) {
		return room < TIGHT_BELOW ? TIGHT : NORMAL;
	}

	static int tabHeight(int room) {
		if (room >= TIGHT_BELOW) return TAB_HEIGHT;
		int fits = (room - TIGHT_ROOM_BESIDES_TABS) / TABS_ABOVE_SETTINGS;
		return Math.max(SMALLEST_TAB_HEIGHT, Math.min(TAB_HEIGHT, fits));
	}

	static int tabTop(int room, int index) {
		Spacing spacing = spacing(room);
		int groupsAbove = index / TABS_PER_GROUP;
		int labels = (groupsAbove + 1) * spacing.label() + groupsAbove * spacing.betweenGroups();
		int tabsAbove = index * (tabHeight(room) + spacing.betweenTabs());
		return spacing.top() + labels + tabsAbove;
	}

	static int labelTop(int room, int group) {
		return tabTop(room, group * TABS_PER_GROUP) - spacing(room).labelAboveTab();
	}

	private int room() {
		return window.sidebarRoom() - SETTINGS_ROOM;
	}

	int left() {
		return window.left() + window.pixels(SIDE_GAP);
	}

	int right() {
		return window.left() + window.pixels(WindowLayout.SIDEBAR_WIDTH - SIDE_GAP);
	}

	int height(Tab tab) {
		return tab == Tab.SETTINGS ? TAB_HEIGHT : tabHeight(room());
	}

	int top(Tab tab) {
		if (tab == Tab.SETTINGS) return window.bottom() - window.pixels(SETTINGS_BOTTOM + TAB_HEIGHT);
		return window.sidebarTop() + window.pixels(tabTop(room(), tab.ordinal()));
	}

	int labelTop(int group) {
		return window.sidebarTop() + window.pixels(labelTop(room(), group));
	}

	Tab at(Pointer pointer) {
		if (pointer.mouseX() < left() || pointer.mouseX() >= right()) return null;
		for (Tab tab : Tab.ALL) {
			int top = top(tab);
			if (pointer.between(top, top + window.pixels(height(tab)))) return tab;
		}
		return null;
	}
}
