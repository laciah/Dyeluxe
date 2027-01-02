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
	private static final int TIGHT_TOP_GAP = 2;
	private static final int TIGHT_LABEL_ROOM = 10;
	private static final int TIGHT_LABEL_ABOVE_TAB = 9;
	private static final int TIGHT_GROUP_GAP = 1;
	private static final int TIGHT_TAB_GAP = 1;
	private static final Spacing NORMAL = new Spacing(TOP_GAP, LABEL_ROOM, LABEL_ABOVE_TAB, GROUP_GAP, TAB_GAP);
	private static final Spacing TIGHT = new Spacing(
			TIGHT_TOP_GAP, TIGHT_LABEL_ROOM, TIGHT_LABEL_ABOVE_TAB, TIGHT_GROUP_GAP, TIGHT_TAB_GAP);
	private static final int TABS_ABOVE_SETTINGS = Tab.ALL.size() - 1;
	private static final int ROOM_BESIDES_TABS = roomBesidesTabs(NORMAL);
	private static final int TIGHT_ROOM_BESIDES_TABS = roomBesidesTabs(TIGHT);
	private static final int TAB_HEIGHT = 24;
	private static final int SMALLEST_NORMAL_TAB_HEIGHT = 21;
	private static final int SMALLEST_TAB_HEIGHT = 13;
	private static final int SIDE_GAP = 5;
	private static final int SETTINGS_BOTTOM = 6;
	private static final int ROOM_ABOVE_LINE = 10;
	static final int ROOM_BELOW_LINE = 10;
	private static final int SETTINGS_ROOM = TAB_HEIGHT + SETTINGS_BOTTOM + ROOM_BELOW_LINE;

	private final WindowLayout window;

	SidebarLayout(WindowLayout window) {
		this.window = window;
	}

	private static int roomBesidesTabs(Spacing spacing) {
		int groups = TabGroup.ALL.size();
		int labels = groups * spacing.label() + (groups - 1) * spacing.betweenGroups();
		return spacing.top() + labels + (TABS_ABOVE_SETTINGS - 1) * spacing.betweenTabs();
	}

	private static int normalTabHeight(int room) {
		return Math.min(TAB_HEIGHT, (room - ROOM_BESIDES_TABS - ROOM_ABOVE_LINE) / TABS_ABOVE_SETTINGS);
	}

	private static boolean isTight(int room) {
		return normalTabHeight(room) < SMALLEST_NORMAL_TAB_HEIGHT;
	}

	private static Spacing spacing(int room) {
		return isTight(room) ? TIGHT : NORMAL;
	}

	static int tabHeight(int room) {
		if (!isTight(room)) return normalTabHeight(room);
		int fits = (room - TIGHT_ROOM_BESIDES_TABS) / TABS_ABOVE_SETTINGS;
		return Math.max(SMALLEST_TAB_HEIGHT, Math.min(SMALLEST_NORMAL_TAB_HEIGHT, fits));
	}

	static int tabTop(int room, Tab tab) {
		Spacing spacing = spacing(room);
		int groupsAbove = tab.group.ordinal();
		int labels = (groupsAbove + 1) * spacing.label() + groupsAbove * spacing.betweenGroups();
		int tabsAbove = tab.ordinal() * (tabHeight(room) + spacing.betweenTabs());
		return spacing.top() + labels + tabsAbove;
	}

	static int labelTop(int room, TabGroup group) {
		return tabTop(room, group.firstTab()) - spacing(room).labelAboveTab();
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
		return window.sidebarTop() + window.pixels(tabTop(room(), tab));
	}

	int labelTop(TabGroup group) {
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
