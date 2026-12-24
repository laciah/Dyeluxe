package com.dyeluxe.slayer;

import com.dyeluxe.totem.PopMode;

record SlayerHelmetResult(SlayerDrop drop, boolean doubled) {
	PopMode mode() {
		return doubled ? PopMode.DOUBLED : PopMode.DELETED;
	}
}
