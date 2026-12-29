package com.dyeluxe.badge.upload;

import java.util.Set;
import java.util.regex.Pattern;

record UploadedPicture(String file, int width, int height) {
	private static final Pattern FILE = Pattern.compile("[0-9a-f]{64}");
	private static final Set<Integer> HEIGHTS = Set.of(40, 160);
	private static final int WIDEST_IN_HEIGHTS = 2;

	boolean isAllowed() {
		return FILE.matcher(file).matches() && HEIGHTS.contains(height)
				&& width >= 1 && width <= height * WIDEST_IN_HEIGHTS;
	}

	String fileName() {
		return file + PictureFiles.ENDING;
	}
}
