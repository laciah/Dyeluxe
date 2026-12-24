package com.dyeluxe.config;

import com.dyeluxe.Dyeluxe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;

public final class OldFiles {
	private OldFiles() {}

	public static void tidy() {
		try {
			moveOldFolder(FabricLoader.getInstance().getConfigDir());
			Files.deleteIfExists(SafeFile.config("neu-dyes.json"));
		} catch (IOException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not tidy up files from older versions", error);
		}
	}

	private static void moveOldFolder(Path config) throws IOException {
		Path old = config.resolve("dyes");
		Path current = config.resolve("dyeluxe");
		if (Files.isDirectory(old) && !Files.exists(current)) Files.move(old, current);
	}
}
