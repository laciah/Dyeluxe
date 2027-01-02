package com.dyeluxe.pirate;

import com.dyeluxe.aura.Auras;
import com.dyeluxe.pirate.timeline.PopupClock;
import com.dyeluxe.screenshot.AutoScreenshot;
import net.minecraft.client.Minecraft;

public final class DyeExtras implements PopupExtras {
	private final String dyeName;
	private boolean auraPending;
	private boolean screenshotPending;

	public DyeExtras(String dyeName, boolean aura, boolean screenshot) {
		this.dyeName = dyeName;
		auraPending = aura;
		screenshotPending = screenshot;
	}

	@Override
	public void tick(Minecraft client, PopupClock clock, double seconds, boolean deleted) {
		if (screenshotPending && seconds >= clock.screenshotAt(deleted)) {
			screenshotPending = false;
			AutoScreenshot.take(dyeName);
		}
		if (auraPending && client.player != null && seconds >= clock.aura()) {
			auraPending = false;
			Auras.start(dyeName);
		}
	}

	@Override
	public void beforeDrawing() {
		HeldChat.release(true);
	}
}
