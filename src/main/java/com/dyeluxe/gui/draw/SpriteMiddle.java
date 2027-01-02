package com.dyeluxe.gui.draw;

import net.minecraft.client.renderer.texture.SpriteContents;

record SpriteMiddle(double across, double down) {
	static final SpriteMiddle CENTRED = new SpriteMiddle(0.5, 0.5);

	private static final int FIRST_FRAME = 0;

	static SpriteMiddle of(SpriteContents sprite) {
		int left = sprite.width();
		int top = sprite.height();
		int right = 0;
		int bottom = 0;
		for (int pixelY = 0; pixelY < sprite.height(); pixelY++) {
			for (int pixelX = 0; pixelX < sprite.width(); pixelX++) {
				if (sprite.isTransparent(FIRST_FRAME, pixelX, pixelY)) continue;
				left = Math.min(left, pixelX);
				top = Math.min(top, pixelY);
				right = Math.max(right, pixelX + 1);
				bottom = Math.max(bottom, pixelY + 1);
			}
		}
		if (right == 0) return CENTRED;
		return new SpriteMiddle((left + right) / 2.0 / sprite.width(), (top + bottom) / 2.0 / sprite.height());
	}
}
