package com.dyeluxe;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

final class DyeHeads {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");
	private static final int MAX_SKIN_BYTES = 1 << 20;
	private static final long RETRY_NANOS = 30_000_000_000L;
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.followRedirects(HttpClient.Redirect.NEVER)
			.build();
	private static final ExecutorService WORKER = Executors.newFixedThreadPool(3, r -> {
		Thread t = new Thread(r, "Dyeluxe heads");
		t.setDaemon(true);
		t.setPriority(Thread.MIN_PRIORITY);
		return t;
	});

	private static final class Look {
		final boolean grey;
		final Map<String, Identifier> ready = new ConcurrentHashMap<>();
		final Set<String> pending = ConcurrentHashMap.newKeySet();
		final Map<String, Long> retryAt = new ConcurrentHashMap<>();

		Look(boolean grey) {
			this.grey = grey;
		}
	}

	private static final Look COLOUR = new Look(false), GREY = new Look(true);
	private static final Map<String, Skin> SKINS = new ConcurrentHashMap<>();
	private static final Map<String, int[]> FACES = new ConcurrentHashMap<>();
	private static final Map<String, Object> LOCKS = new ConcurrentHashMap<>();

	private record Skin(int[] argb, int w, int h) {
		int at(int x, int y) {
			return x < 0 || y < 0 || x >= w || y >= h ? 0 : argb[y * w + x];
		}
	}

	private DyeHeads() {}

	static Identifier skin(String dyeName, boolean grey) {
		Look look = grey ? GREY : COLOUR;
		Identifier id = look.ready.get(dyeName);
		if (id != null) return id;
		if (NeuRepo.texture(dyeName) == null) return null;
		Long retry = look.retryAt.get(dyeName);
		if (retry != null && System.nanoTime() - retry < 0) return null;
		if (look.pending.add(dyeName)) WORKER.execute(() -> load(dyeName, look, () -> {}));
		return null;
	}

	static void whenReady(String dyeName, Runnable done) {
		if (COLOUR.ready.containsKey(dyeName) || NeuRepo.texture(dyeName) == null) done.run();
		else Thread.ofVirtual().name("Dyeluxe head").start(() -> load(dyeName, COLOUR, done));
	}

	private static void load(String dyeName, Look look, Runnable done) {
		NativeImage img = null;
		try {
			img = image(skin(dyeName), look.grey);
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not read the {} head", dyeName, e);
			look.retryAt.put(dyeName, System.nanoTime() + RETRY_NANOS);
		}
		NativeImage got = img;
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			if (got != null) {
				if (look.ready.containsKey(dyeName)) {
					got.close();
				} else {
					String slug = dyeName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
					Identifier id = Identifier.fromNamespaceAndPath("dyeluxe", "head/" + slug + (look.grey ? "_grey" : ""));
					client.getTextureManager().register(id, new DynamicTexture(() -> "Dyeluxe head " + dyeName, got));
					look.ready.put(dyeName, id);
				}
			}
			look.pending.remove(dyeName);
			done.run();
		});
	}

	private static NativeImage image(Skin skin, boolean grey) {
		NativeImage img = new NativeImage(skin.w, skin.h, true);
		for (int y = 0; y < skin.h; y++) {
			for (int x = 0; x < skin.w; x++) {
				int c = skin.at(x, y);
				if (grey) {
					int v = (int) Math.round(0.2126 * (c >> 16 & 255) + 0.7152 * (c >> 8 & 255) + 0.0722 * (c & 255));
					c = c & 0xFF000000 | v << 16 | v << 8 | v;
				}
				img.setPixel(x, y, c);
			}
		}
		return img;
	}

	static int[] faces(String dyeName) {
		if (dyeName == null) return null;
		int[] have = FACES.get(dyeName);
		if (have != null) return have;
		Skin skin = SKINS.get(dyeName);
		if (skin == null) return null;
		int[][] at = {{8, 8}, {0, 8}, {16, 8}, {24, 8}, {8, 0}, {16, 0}};
		int[] px = new int[6 * 64];
		for (int s = 0; s < 6; s++) for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
			int u = at[s][0] + x, v = at[s][1] + y, hat = skin.at(32 + u, v);
			px[s * 64 + y * 8 + x] = (hat >>> 24) != 0 ? hat : skin.at(u, v);
		}
		FACES.put(dyeName, px);
		return px;
	}

	private static Skin skin(String dyeName) throws IOException, InterruptedException {
		synchronized (LOCKS.computeIfAbsent(dyeName, n -> new Object())) {
			Skin have = SKINS.get(dyeName);
			if (have == null) SKINS.put(dyeName, have = read(dyeName));
			return have;
		}
	}

	private static Skin read(String dyeName) throws IOException, InterruptedException {
		String texture = NeuRepo.texture(dyeName);
		if (texture == null) throw new IOException("no skin for " + dyeName);
		JsonObject json = JsonParser.parseString(new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8)).getAsJsonObject();
		String url = json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
		String host = URI.create(url).getHost();
		if (!"textures.minecraft.net".equals(host)) throw new IOException("skin not on textures.minecraft.net: " + host);
		String file = url.substring(url.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9]", "");
		if (file.isEmpty()) throw new IOException("skin url has no file name");
		Path path = SafeFile.config("skins").resolve(file + ".png");
		boolean saved = Files.exists(path);
		byte[] bytes = saved ? Files.readAllBytes(path) : download(file);
		Skin skin;
		try {
			skin = decode(bytes);
		} catch (IOException e) {
			Files.deleteIfExists(path);
			throw e;
		}
		if (!saved) SafeFile.write(path, bytes);
		return skin;
	}

	private static byte[] download(String file) throws IOException, InterruptedException {
		HttpResponse<byte[]> res = HTTP.send(HttpRequest.newBuilder(URI.create("https://textures.minecraft.net/texture/" + file))
				.timeout(Duration.ofSeconds(20)).GET().build(), HttpResponse.BodyHandlers.limiting(HttpResponse.BodyHandlers.ofByteArray(), MAX_SKIN_BYTES));
		if (res.statusCode() != 200) throw new IOException("skin download HTTP " + res.statusCode());
		return res.body();
	}

	static boolean skinSized(byte[] png) {
		if (png.length < 24) return false;
		ByteBuffer head = ByteBuffer.wrap(png);
		int h = head.getInt(20);
		return head.getLong(0) == 0x89504E470D0A1A0AL && head.getInt(16) == 64 && (h == 64 || h == 32);
	}

	private static Skin decode(byte[] bytes) throws IOException {
		if (!skinSized(bytes)) throw new IOException("not a skin");
		try (NativeImage img = NativeImage.read(bytes)) {
			int w = img.getWidth(), h = img.getHeight();
			if (w != 64 || (h != 64 && h != 32)) throw new IOException("not a skin: " + w + "x" + h);
			int[] px = new int[w * h];
			for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) px[y * w + x] = img.getPixel(x, y);
			return new Skin(px, w, h);
		}
	}
}
