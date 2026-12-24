package com.dyeluxe.dye;

import com.dyeluxe.Dyeluxe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class DyeFile {
	private static final String FILE = "/assets/dyeluxe/dyes.txt";
	private static final String TITLE = "=== ";

	private DyeFile() {}

	static List<Dye> read() {
		List<Dye> dyes = new ArrayList<>();
		String title = null;
		List<String> sources = new ArrayList<>();
		for (String line : lines()) {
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

	private static List<String> lines() {
		try (InputStream in = DyeFile.class.getResourceAsStream(FILE)) {
			if (in == null) return List.of();
			return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList();
		} catch (IOException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not read the dye list", error);
			return List.of();
		}
	}
}
