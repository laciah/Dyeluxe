package com.dyeluxe.dungeon.roll;

record TileBox(int width, int height, int gap, int reach, int itemSize, int itemRise) {
	int leftOf(int tile) {
		return tile * (width + gap) + gap / 2;
	}

	boolean shows(double left) {
		return left < reach && left + width > -reach;
	}
}
