package com.dyeluxe.dye;

import com.dyeluxe.config.SafeFile;
import com.dyeluxe.web.Download;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

final class SkinFiles {
	private static final String SITE = "https://textures.minecraft.net/texture/";
	private static final Duration DOWNLOAD_WAIT = Duration.ofSeconds(20);

	private SkinFiles() {}

	static Skin read(String dyeName) throws IOException, InterruptedException {
		String name = DyeLooks.skin(dyeName);
		if (name == null) throw new IOException("no skin for " + dyeName);
		Path file = SafeFile.config("skins").resolve(name + ".png");
		boolean saved = Files.exists(file);
		byte[] png = saved ? Files.readAllBytes(file) : download(name);
		Skin skin;
		try {
			skin = Skin.decode(png);
		} catch (IOException error) {
			Files.deleteIfExists(file);
			throw error;
		}
		if (!saved) SafeFile.write(file, png);
		return skin;
	}

	private static byte[] download(String name) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(SITE + name)).GET().build();
		return Download.of(request, HttpResponse.BodyHandlers.ofByteArray(), DOWNLOAD_WAIT);
	}
}
