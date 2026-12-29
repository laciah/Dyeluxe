package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.ItemIcon;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.item.DropItem;
import com.dyeluxe.other.OtherDropKind;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class KindTabs {
	private static final List<OtherDropKind> ALL = List.of(OtherDropKind.values());
	private static final int WIDTH = 82;
	private static final int ICON = 16;
	private static final int GAP = 5;
	private static final int CORNER = 4;
	private static final int ACCENT_LINE = 2;

	private final Painter draw;
	private final Pointer pointer;
	private final Accent accent;
	private final Map<OtherDropKind, Label> names = new EnumMap<>(OtherDropKind.class);
	private final Map<OtherDropKind, ItemIcon> icons = new EnumMap<>(OtherDropKind.class);
	private final Map<OtherDropKind, HitBox> tabs = new EnumMap<>(OtherDropKind.class);
	private OtherDropKind chosen = OtherDropKind.FISHING;

	KindTabs(Painter draw, Pointer pointer, Accent accent) {
		this.draw = draw;
		this.pointer = pointer;
		this.accent = accent;
		for (OtherDropKind kind : ALL) {
			names.put(kind, new Label(kind.label()));
			tabs.put(kind, new HitBox());
		}
	}

	private static ItemIcon iconOf(OtherDropKind kind) {
		DropItem item = switch (kind) {
			case FISHING -> DropItem.plain(() -> Items.FISHING_ROD);
			case DIANA -> DropItem.fromHypixelsPack("community_center/mayor/diana/ancestral_spade")
					.withoutPack(() -> Items.GOLDEN_SHOVEL);
		};
		return new ItemIcon(item.stack(kind.name()));
	}

	OtherDropKind chosen() {
		return chosen;
	}

	void draw(int left, int top, int height, boolean canHover) {
		int tabLeft = left;
		for (OtherDropKind kind : ALL) {
			HitBox tab = tabs.get(kind);
			tab.set(tabLeft, top, tabLeft + draw.pixels(WIDTH), top + height);
			drawTab(kind, tab, canHover && pointer.in(tab));
			tabLeft = tab.right();
		}
	}

	private void drawTab(OtherDropKind kind, HitBox tab, boolean hovered) {
		boolean isChosen = kind == chosen;
		if (isChosen) {
			int corner = draw.pixels(CORNER);
			draw.roundTop(tab.left(), tab.top(), tab.right(), tab.bottom(), corner, Palette.TILE);
			draw.roundTopEdge(tab.left(), tab.top(), tab.right(), draw.pixels(ACCENT_LINE), corner, accent.bright());
		}
		Label name = names.get(kind);
		int height = tab.bottom() - tab.top();
		int contentWidth = draw.pixels(ICON + GAP) + draw.width(name);
		int iconLeft = (tab.left() + tab.right() - contentWidth) / 2;
		int iconTop = tab.top() + (height - draw.pixels(ICON)) / 2;
		boolean lit = isChosen || hovered;
		icons.computeIfAbsent(kind, KindTabs::iconOf)
				.draw(draw, iconLeft, iconTop, draw.pixels(ICON), lit ? Palette.WHITE : Palette.ICON_DIM);
		int textTop = tab.top() + (height - draw.pixels(Painter.TEXT_HEIGHT)) / 2;
		int textColour = isChosen ? Palette.TAB_TEXT_CHOSEN : hovered ? Palette.TAB_TEXT_HOVER : Palette.TAB_TEXT;
		draw.text(name, iconLeft + draw.pixels(ICON + GAP), textTop, textColour, true);
	}

	boolean click() {
		for (OtherDropKind kind : ALL) {
			if (!pointer.in(tabs.get(kind))) continue;
			chosen = kind;
			return true;
		}
		return false;
	}
}
