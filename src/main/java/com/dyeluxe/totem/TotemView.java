package com.dyeluxe.totem;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

final class TotemView {
	private static final float HALF_SCREEN = 0.5f;

	private float aspect;
	private float drift;
	private float depth;
	private float scale;

	static float aspect(Minecraft client) {
		Window window = client.getWindow();
		return window.getWidth() / (float) Math.max(1, window.getHeight());
	}

	void moveTo(float progress) {
		float angle = TotemCurve.angle(progress);
		aspect = aspect(Minecraft.getInstance());
		drift = TotemCurve.drift(angle);
		depth = TotemCurve.depth(angle);
		scale = HALF_SCREEN / (depth * TotemCurve.HALF_VIEW);
	}

	float swayX(float offset) {
		return offset * TotemCurve.SWAY * aspect * drift * scale;
	}

	float swayY(float offset) {
		return offset * TotemCurve.SWAY * drift * scale;
	}

	float aspect() {
		return aspect;
	}

	float depth() {
		return depth;
	}

	float scale() {
		return scale;
	}
}
