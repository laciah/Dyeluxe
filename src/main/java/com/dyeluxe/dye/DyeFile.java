package com.dyeluxe.dye;

import com.dyeluxe.file.ModFile;

import java.util.ArrayList;
import java.util.List;

final class DyeFile {
	private static final String FILE = "dyes.txt";
	private static final String TITLE = "=== ";

	private DyeFile() {}

	static List<Dye> read() {
		List<Dye> dyes = new ArrayList<>();
		String title = null;
		List<String> sources = new ArrayList<>();
		for (String line : ModFile.lines(FILE)) {
			if (!line.startsWith(TITLE)) {
				sources.add(line);
				continue;
			}
			if (title != null) dyes.add(Dye.read(title, sources));
			title = line.substring(TITLE.length()).strip();
			sources.clear();
		}
		if (title != null) dyes.add(Dye.read(title, sources));
		return dyes;
	}
}
