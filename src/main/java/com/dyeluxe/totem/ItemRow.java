package com.dyeluxe.totem;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ItemRow {
	public static final int MOST = 5;

	static final ItemRow EMPTY = new ItemRow(List.of());

	private static final float ONE_ITEM_WIDTH = 0.42f;
	private static final float BETWEEN_PAIR = 0.38f;
	private static final float MOST_OF_SCREEN = 0.94f;

	record Spot(ItemStack stack, float middle, boolean deleted) {}

	private final float[] widths;
	private final float[] middles;
	private final float totalWidth;
	private final List<Spot> spots = new ArrayList<>();
	private final boolean anyDeleted;

	ItemRow(List<SmallItem> items) {
		widths = new float[items.size()];
		middles = new float[items.size()];
		float total = 0;
		for (int index = 0; index < widths.length; index++) {
			widths[index] = items.get(index).doubled() ? ONE_ITEM_WIDTH + BETWEEN_PAIR : ONE_ITEM_WIDTH;
			total += widths[index];
		}
		totalWidth = total;

		float left = -totalWidth / 2;
		for (int index = 0; index < middles.length; index++) {
			middles[index] = left + widths[index] / 2;
			left += widths[index];
			addSpots(items.get(index), middles[index]);
		}
		anyDeleted = items.stream().anyMatch(SmallItem::deleted);
	}

	private void addSpots(SmallItem item, float middle) {
		if (item.doubled()) {
			spots.add(new Spot(item.stack(), middle - BETWEEN_PAIR / 2, false));
			spots.add(new Spot(item.stack(), middle + BETWEEN_PAIR / 2, false));
		} else {
			spots.add(new Spot(item.stack(), middle, item.deleted()));
		}
	}

	public float width(int item) {
		return widths[item];
	}

	public float middle(int item) {
		return middles[item];
	}

	public float shrink(float aspect) {
		if (totalWidth <= ONE_ITEM_WIDTH) return 1;
		return Math.min(1, MOST_OF_SCREEN * aspect / totalWidth);
	}

	float totalWidth() {
		return totalWidth;
	}

	List<Spot> spots() {
		return spots;
	}

	boolean anyDeleted() {
		return anyDeleted;
	}

	static float shift(float middle, float shrink) {
		return middle * shrink * 2 * TotemCurve.HALF_VIEW;
	}
}
