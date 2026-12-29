package com.dyeluxe.badge.upload;

enum PictureSize {
	BESIDE_NAMES('\uE000', 10, -1),
	IN_TAB_LIST('\uE001', 7, 0.5F);

	final char letter;
	final float height;
	final float top;

	PictureSize(char letter, float height, float top) {
		this.letter = letter;
		this.height = height;
		this.top = top;
	}
}
