package com.dyeluxe.badge.upload;

import com.dyeluxe.badge.Badge;
import net.minecraft.network.chat.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class LoadedPictures {
	private static final Map<UploadedPicture, PictureFont> FONTS = new HashMap<>();

	private LoadedPictures() {}

	public static void keepOnly(Collection<Badge> worn) {
		Set<UploadedPicture> wanted = new HashSet<>();
		for (Badge badge : worn) {
			if (badge instanceof UploadedBadge(UploadedPicture picture)) wanted.add(picture);
		}
		FONTS.entrySet().removeIf(loaded -> {
			if (wanted.contains(loaded.getKey())) return false;
			loaded.getValue().close();
			return true;
		});
		for (UploadedPicture picture : wanted) FONTS.computeIfAbsent(picture, PictureFont::new).addToGame();
	}

	static boolean isReady(UploadedPicture picture) {
		PictureFont font = FONTS.get(picture);
		return font != null && font.isInGame();
	}

	static Component textOf(UploadedPicture picture, PictureSize size) {
		return FONTS.get(picture).text(size);
	}
}
