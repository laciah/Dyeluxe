package com.dyeluxe.badge.upload;

import com.dyeluxe.badge.Badge;
import net.minecraft.network.chat.Component;

public record UploadedBadge(UploadedPicture picture) implements Badge {
	@Override
	public boolean isReady() {
		return LoadedPictures.isReady(picture);
	}

	@Override
	public Component shown() {
		return LoadedPictures.textOf(picture, PictureSize.BESIDE_NAMES);
	}

	@Override
	public Component shownInTabList() {
		return LoadedPictures.textOf(picture, PictureSize.IN_TAB_LIST);
	}
}
