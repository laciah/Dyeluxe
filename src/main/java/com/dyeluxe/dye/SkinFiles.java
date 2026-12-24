package com.dyeluxe.dye;

import com.dyeluxe.config.SafeFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

final class SkinFiles {
	private static final String SITE = "https://textures.minecraft.net/texture/";
	private static final int BIGGEST_FILE = 1024 * 1024;
	private static final int HTTP_OK = 200;
	private static final Duration CONNECT_WAIT = Duration.ofSeconds(10);
	private static final Duration DOWNLOAD_WAIT = Duration.ofSeconds(20);
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(CONNECT_WAIT)
			.followRedirects(HttpClient.Redirect.NEVER)
			.build();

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
		HttpRequest request = HttpRequest.newBuilder(URI.create(SITE + name))
				.timeout(DOWNLOAD_WAIT).GET().build();
		HttpResponse.BodyHandler<byte[]> limited = HttpResponse.BodyHandlers.limiting(
				HttpResponse.BodyHandlers.ofByteArray(), BIGGEST_FILE);
		HttpResponse<byte[]> response = HTTP.send(request, limited);
		if (response.statusCode() != HTTP_OK) throw new IOException("skin download HTTP " + response.statusCode());
		return response.body();
	}
}
