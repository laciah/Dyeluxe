package com.dyeluxe;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

final class DyeHeads {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");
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

	private static final Map<String, Identifier> READY = new ConcurrentHashMap<>();
	private static final Set<String> PENDING = ConcurrentHashMap.newKeySet();
	private static final Map<String, Long> RETRY_AT = new ConcurrentHashMap<>();
	private static final Map<String, Skin> SKINS = new ConcurrentHashMap<>();

	private record Skin(int[] argb, int w, int h) {
		int at(int x, int y) {
			return x < 0 || y < 0 || x >= w || y >= h ? 0 : argb[y * w + x];
		}
	}

	private DyeHeads() {}

	static Identifier skin(String dyeName, boolean grey) {
		String key = dyeName + (grey ? "|grey" : "|colour");
		Identifier id = READY.get(key);
		if (id != null) return id;
		Long retry = RETRY_AT.get(key);
		if (retry != null && System.nanoTime() < retry) return null;
		if (!PENDING.add(key)) return null;
		WORKER.execute(() -> {
			try {
				Skin skin = skin(dyeName);
				if (skin == null) {
					PENDING.remove(key);
					return;
				}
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
				Identifier tid = Identifier.fromNamespaceAndPath("dyeluxe", "menu_head/" + slug(dyeName) + (grey ? "_grey" : ""));
				Minecraft.getInstance().execute(() -> {
					Minecraft.getInstance().getTextureManager().register(tid, new DynamicTexture(() -> "Dyeluxe menu head " + dyeName, img));
					READY.put(key, tid);
				});
			} catch (Exception e) {
				LOGGER.warn("[Dyeluxe] Could not read the {} head", dyeName, e);
				RETRY_AT.put(key, System.nanoTime() + 30_000_000_000L);
				PENDING.remove(key);
			}
		});
		return null;
	}

	static NativeImage render(String dyeName, int size) throws IOException, InterruptedException {
		Skin skin = skin(dyeName);
		return skin == null ? null : draw(skin, size);
	}

	private static final Map<String, Identifier> SKIN_TEX = new ConcurrentHashMap<>();

	static Identifier skinTextureNow(String dyeName) {
		return SKIN_TEX.get(dyeName);
	}

	static void skinTexture(String dyeName, java.util.function.Consumer<Identifier> done) {
		Identifier have = SKIN_TEX.get(dyeName);
		if (have != null) {
			done.accept(have);
			return;
		}
		WORKER.execute(() -> {
			NativeImage img = null;
			try {
				Skin skin = skin(dyeName);
				if (skin != null) {
					img = new NativeImage(skin.w, skin.h, true);
					for (int y = 0; y < skin.h; y++) for (int x = 0; x < skin.w; x++) img.setPixel(x, y, skin.at(x, y));
				}
			} catch (Exception e) {
				LOGGER.warn("[Dyeluxe] Could not read the {} skin", dyeName, e);
			}
			NativeImage got = img;
			Minecraft.getInstance().execute(() -> {
				if (got == null) {
					done.accept(null);
					return;
				}
				Identifier id = Identifier.fromNamespaceAndPath("dyeluxe", "skin/" + slug(dyeName));
				Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Dyeluxe skin " + dyeName, got));
				SKIN_TEX.put(dyeName, id);
				done.accept(id);
			});
		});
	}

	static void facesAsync(String dyeName, java.util.function.Consumer<int[]> done) {
		WORKER.execute(() -> {
			int[] px = null;
			try {
				Skin skin = skin(dyeName);
				if (skin != null) {
					int[][] at = {{8, 8}, {0, 8}, {16, 8}, {24, 8}, {8, 0}, {16, 0}};
					px = new int[6 * 64];
					for (int s = 0; s < 6; s++) for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
						int u = at[s][0] + x, v = at[s][1] + y, hat = skin.at(32 + u, v);
						px[s * 64 + y * 8 + x] = (hat >>> 24) != 0 ? hat : skin.at(u, v);
					}
				}
			} catch (Exception e) {
				LOGGER.warn("[Dyeluxe] Could not read the {} head", dyeName, e);
			}
			int[] got = px;
			Minecraft.getInstance().execute(() -> done.accept(got));
		});
	}
	private static String slug(String s) {
		return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
	}

	private static Skin skin(String dyeName) throws IOException, InterruptedException {
		Skin cached = SKINS.get(dyeName);
		if (cached != null) return cached;
		String texture = NeuRepo.texture(dyeName);
		if (texture == null) return null;
		JsonObject json = JsonParser.parseString(new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8))
				.getAsJsonObject();
		String url = json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
		String host = URI.create(url).getHost();
		if (host == null || !host.equals("textures.minecraft.net")) throw new IOException("skin not on textures.minecraft.net: " + host);
		String file = url.substring(url.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9]", "");
		if (file.isEmpty()) throw new IOException("skin url has no file name");
		Path path = FabricLoader.getInstance().getConfigDir().resolve("dyeluxe").resolve("skins").resolve(file + ".png");
		byte[] bytes;
		if (Files.exists(path)) {
			bytes = Files.readAllBytes(path);
		} else {
			HttpResponse<byte[]> res = HTTP.send(HttpRequest.newBuilder(URI.create(url.replace("http://", "https://")))
					.timeout(Duration.ofSeconds(20)).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
			if (res.statusCode() != 200) throw new IOException("skin download HTTP " + res.statusCode());
			bytes = res.body();
			if (bytes.length > 1 << 20) throw new IOException("skin download too big: " + bytes.length + " bytes");
			Files.createDirectories(path.getParent());
			Path tmp = path.resolveSibling(file + ".png.tmp");
			Files.write(tmp, bytes);
			Files.move(tmp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
		}
		NativeImage read;
		try {
			read = NativeImage.read(bytes);
		} catch (IOException e) {
			Files.deleteIfExists(path);
			throw e;
		}
		try (NativeImage img = read) {
			int w = img.getWidth(), h = img.getHeight();
			if (w != 64 || (h != 64 && h != 32)) {
				Files.deleteIfExists(path);
				throw new IOException("not a skin: " + w + "x" + h);
			}
			int[] px = new int[w * h];
			for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) px[y * w + x] = img.getPixel(x, y);
			Skin s = new Skin(px, w, h);
			SKINS.put(dyeName, s);
			return s;
		}
	}

	private record Face(int sx, int sy, double a, double b, double c, double d, double e, double f, double shade) {
		int sample(Skin skin, double x, double y) {
			double det = a * d - b * c;
			double px = x - e, py = y - f;
			double u = (d * px - c * py) / det, v = (-b * px + a * py) / det;
			if (u < 0 || v < 0 || u >= 8 || v >= 8) return 0;
			int argb = skin.at(sx + (int) u, sy + (int) v);
			if ((argb >>> 24) == 0 || shade == 0) return argb;
			double k = 1 - shade;
			int r = (int) ((argb >> 16 & 255) * k), g = (int) ((argb >> 8 & 255) * k), bl = (int) ((argb & 255) * k);
			return argb & 0xFF000000 | r << 16 | g << 8 | bl;
		}
	}

	private static Face[] cube(double k, boolean hat, double cx, double cy) {
		double cos = Math.cos(Math.PI / 6), sin = Math.sin(Math.PI / 6);
		double w = 8 * k * cos, h = 8 * k * sin, top = cy - 4 * k;
		int ox = hat ? 32 : 0;
		return new Face[] {
				new Face(8 + ox, 0, k * cos, k * sin, -k * cos, k * sin, cx, top - h, 0),
				new Face(8 + ox, 8, k * cos, k * sin, 0, k, cx - w, top, 0.12),
				new Face(16 + ox, 8, k * cos, -k * sin, 0, k, cx, top + h, 0.28)};
	}

	private static NativeImage draw(Skin skin, int size) {
		double k = size / 72.0 * 4.4 * 0.86, cx = size / 2.0, cy = size / 2.0;
		Face[] base = cube(k, false, cx, cy), hat = cube(k * 1.0625, true, cx, cy);
		Face[] order = {hat[2], hat[1], hat[0], base[2], base[1], base[0]};
		int n = 4;
		float[] px = new float[size * size * 4];
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double r = 0, g = 0, b = 0, a = 0;
				for (int i = 0; i < n; i++) {
					for (int j = 0; j < n; j++) {
						double qx = x + (j + 0.5) / n, qy = y + (i + 0.5) / n;
						int c = 0;
						for (Face face : order) {
							c = face.sample(skin, qx, qy);
							if ((c >>> 24) != 0) break;
						}
						double al = (c >>> 24) / 255.0;
						r += (c >> 16 & 255) * al;
						g += (c >> 8 & 255) * al;
						b += (c & 255) * al;
						a += al;
					}
				}
				if (a > 0) {
					int o = (y * size + x) * 4;
					int mid = at(order, skin, x + 0.5, y + 0.5);
					if ((mid >>> 24) != 0) {
						px[o] = mid >> 16 & 255;
						px[o + 1] = mid >> 8 & 255;
						px[o + 2] = mid & 255;
					} else {
						px[o] = (float) (r / a);
						px[o + 1] = (float) (g / a);
						px[o + 2] = (float) (b / a);
					}
					px[o + 3] = (float) (a / (n * n));
				}
			}
		}
		NativeImage out = new NativeImage(size, size, true);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				int o = (y * size + x) * 4;
				int argb = 0;
				if (px[o + 3] > 0) {
					argb = Math.round(px[o + 3] * 255) << 24 | Math.round(px[o]) << 16 | Math.round(px[o + 1]) << 8 | Math.round(px[o + 2]);
				}
				out.setPixel(x, y, argb);
			}
		}
		return out;
	}

	private static int at(Face[] order, Skin skin, double x, double y) {
		for (Face face : order) {
			int c = face.sample(skin, x, y);
			if ((c >>> 24) != 0) return c;
		}
		return 0;
	}
}
