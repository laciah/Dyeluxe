package com.dyeluxe.file;

import com.dyeluxe.Dyeluxe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ModFile {
	private static final String FOLDER = "/assets/dyeluxe/";

	private ModFile() {}

	public static List<String> lines(String name) {
		try (InputStream in = ModFile.class.getResourceAsStream(FOLDER + name)) {
			if (in == null) throw new IOException("The file is missing");
			return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList();
		} catch (IOException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not read {}", name, error);
			return List.of();
		}
	}
}
