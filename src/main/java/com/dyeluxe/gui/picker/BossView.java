package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.slayer.SlayerBoss;

final class BossView {
	private static final int CORNER = 4;

	private final Painter draw;
	private final ModelStage stage;

	BossView(Painter draw, Pointer pointer, FrameClock clock) {
		this.draw = draw;
		stage = new ModelStage(draw, pointer, clock);
	}

	void draw(SlayerBoss boss, int left, int top, int right, int bottom) {
		draw.round(left, top, right, bottom, draw.pixels(CORNER), Palette.BOSS_ROOM);
		if (!BossModel.ready(boss)) return;
		BossModel model = BossModel.of(boss, stage.age());
		stage.draw(model.state(), model.size(), left, top, right, bottom);
	}
}
