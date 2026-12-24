package com.dyeluxe.gui.page;

import net.minecraft.client.Minecraft;

public final class InWorld {
	private InWorld() {}

	public static boolean now() {
		return Minecraft.getInstance().player != null;
	}
}
