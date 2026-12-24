package com.dyeluxe.totem;

import com.dyeluxe.screenshot.AutoScreenshot;
import net.minecraft.client.Minecraft;

final class PopScreenshot {
	private static final int USUAL_TICK = 11;
	private static final int DELETED_TICK = (int) Math.floor(TotemCurve.PEAK * TotemCurve.TICKS);

	private volatile String dye;

	void reset() {
		dye = null;
	}

	void takeSoon(String dyeName) {
		dye = dyeName;
	}

	void tick(Minecraft client) {
		String wanted = dye;
		if (wanted == null || client.player == null) return;
		var activation = client.player.itemActivation();
		if (!activation.isActive()) {
			dye = null;
			return;
		}
		int wantedTick = TotemPop.mode() == PopMode.DELETED ? DELETED_TICK : USUAL_TICK;
		int ticksPassed = TotemCurve.TICKS - activation.ticks();
		if (ticksPassed < wantedTick) return;
		dye = null;
		AutoScreenshot.take(wanted);
	}
}
