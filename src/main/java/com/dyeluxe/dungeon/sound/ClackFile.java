package com.dyeluxe.dungeon.sound;

import com.dyeluxe.file.ModFile;

import java.util.List;

final class ClackFile {
	private static final String FILE = "clack.txt";
	private static final String TITLE = "===";

	private ClackFile() {}

	static List<SoundSlice> read() {
		return ModFile.lines(FILE).stream()
				.filter(line -> !line.isBlank() && !line.startsWith(TITLE))
				.map(SoundSlice::read)
				.toList();
	}
}
