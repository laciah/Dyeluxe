package com.dyeluxe;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;

final class SafeFile {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	private SafeFile() {}

	static Path config(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve("dyeluxe").resolve(name);
	}

	static void write(Path file, byte[] bytes) throws IOException {
		Files.createDirectories(file.getParent());
		Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
		Files.write(tmp, bytes);
		try {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	static void write(Path file, String text) throws IOException {
		write(file, text.getBytes(StandardCharsets.UTF_8));
	}

	static void save(Path file, Properties p, String note) {
		try {
			StringWriter out = new StringWriter();
			p.store(out, note);
			write(file, out.toString());
		} catch (IOException e) {
			LOGGER.warn("[Dyeluxe] Could not save {}", file, e);
		}
	}

	static Properties load(Path file) {
		if (!Files.exists(file)) return null;
		Properties p = new Properties();
		try (Reader in = Files.newBufferedReader(file)) {
			p.load(in);
			return p;
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", file, e);
			return null;
		}
	}
}
