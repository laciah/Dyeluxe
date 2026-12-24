package com.dyeluxe.config;

import com.dyeluxe.Dyeluxe;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class SafeFile {
	private SafeFile() {}

	public static Path config(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve("dyeluxe").resolve(name);
	}

	public static void write(Path file, byte[] bytes) throws IOException {
		Files.createDirectories(file.getParent());
		Path unfinished = file.resolveSibling(file.getFileName() + ".tmp");
		Files.write(unfinished, bytes);
		try {
			Files.move(unfinished, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException error) {
			Files.move(unfinished, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	public static void write(Path file, String text) throws IOException {
		write(file, text.getBytes(StandardCharsets.UTF_8));
	}

	public static void save(Path file, Properties properties, String note) {
		try {
			StringWriter text = new StringWriter();
			properties.store(text, note);
			write(file, text.toString());
		} catch (IOException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not save {}", file, error);
		}
	}

	public static Properties load(Path file) {
		if (!Files.exists(file)) return null;
		Properties properties = new Properties();
		try (Reader in = Files.newBufferedReader(file)) {
			properties.load(in);
			return properties;
		} catch (IOException | IllegalArgumentException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", file, error);
			return null;
		}
	}
}
