package com.dyeluxe.badge;

import net.minecraft.network.chat.Component;

public interface Badge {
	Component shown();

	default Component shownInTabList() {
		return shown();
	}

	default boolean isReady() {
		return true;
	}
}
