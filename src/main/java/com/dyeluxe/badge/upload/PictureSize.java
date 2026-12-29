package com.dyeluxe.badge.upload;

enum PictureSize {
	BESIDE_NAMES('\uE000', 8, 0, 2),
	IN_TAB_LIST('\uE001', 7, 0.5F, 0);

	final char letter;
	final float height;
	final float top;
	final int closerToName;

	PictureSize(char letter, float height, float top, int closerToName) {
		this.letter = letter;
		this.height = height;
		this.top = top;
		this.closerToName = closerToName;
	}
}
