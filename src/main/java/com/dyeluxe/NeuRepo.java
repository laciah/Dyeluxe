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
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;

public final class NeuRepo {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	private static final String REPO = "NotEnoughUpdates/NotEnoughUpdates-REPO";
	private static final String BRANCH = "master";
	private static final String USER_AGENT = "Dyeluxe-Mod (Fabric)";
	private static final String API = System.getProperty("dyeluxe.githubApi", "https://api.github.com");
	private static final String RAW = System.getProperty("dyeluxe.githubRaw", "https://raw.githubusercontent.com");

	private static final Pattern TEXTURE_VALUE = Pattern.compile("Value:\"([A-Za-z0-9+/=]+)\"");
	private static final Pattern HEX = Pattern.compile("#([0-9A-Fa-f]{6})");
	private static final Pattern FORMATTING = Pattern.compile("§.");

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();
	private static final ExecutorService DOWNLOADS = Executors.newFixedThreadPool(6, r -> {
		Thread t = new Thread(r, "Dyeluxe NEU download");
		t.setDaemon(true);
		t.setPriority(Thread.MIN_PRIORITY);
		return t;
	});
	private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "Dyeluxe NEU repo");
		t.setDaemon(true);
		return t;
	});

	public enum State { NOT_LOADED, LOADING, LOADED, FAILED }

	record Dye(String sha, String name, String texture, char color, int hex) {}

	private static final int CACHE_VERSION = 4;

	private static volatile State state = State.NOT_LOADED;
	private static volatile Map<String, String> textures = Map.of();
	private static volatile Map<String, Character> colors = Map.of();
	private static volatile Map<String, Integer> hexes = Map.of();
	private static volatile String commit;
	private static volatile String source;
	private static volatile Instant loadedAt;
	private static volatile String lastError;
	private static volatile int lastDownloaded;
	private static volatile CompletableFuture<Void> running;

	private NeuRepo() {}

	public static String texture(String dyeName) {
		return textures.get(dyeName);
	}

	public static Character color(String dyeName) {
		return colors.get(dyeName);
	}

	public static Map<String, Integer> hexes() { return hexes; }
	public static java.util.Set<String> dyeNames() { return textures.keySet(); }

	public static State state() { return state; }
	public static int dyeCount() { return textures.size(); }
	public static String commit() { return commit; }
	public static String shortCommit() { return commit == null ? "none" : commit.substring(0, Math.min(7, commit.length())); }
	public static String source() { return source; }
	public static Instant loadedAt() { return loadedAt; }
	public static String lastError() { return lastError; }
	public static int lastDownloaded() { return lastDownloaded; }
	public static Path cacheFile() {
		String override = System.getProperty("dyeluxe.cacheDir");
		Path dir = override != null ? Path.of(override) : FabricLoader.getInstance().getConfigDir().resolve("dyeluxe");
		return dir.resolve("neu-dyes.json");
	}

	public static synchronized CompletableFuture<Void> load(boolean force) {
		if (running != null && !running.isDone()) return running;
		state = State.LOADING;
		running = CompletableFuture.runAsync(() -> doLoad(force), EXECUTOR);
		return running;
	}

	public static boolean isLoading() {
		return running != null && !running.isDone();
	}

	private static void doLoad(boolean force) {
		Map<String, Dye> cached;
		String cachedCommit;
		try {
			cached = readCache();
			cachedCommit = cachedCommit();
		} catch (RuntimeException e) {
			LOGGER.warn("[Dyeluxe] NEU cache unreadable, downloading again", e);
			cached = Map.of();
			cachedCommit = null;
		}

		if (!cached.isEmpty() && textures.isEmpty()) {
			publish(cached, cachedCommit, "cache");
		}

		try {
			String latest = fetchLatestCommit();

			if (!force && latest.equals(cachedCommit) && !cached.isEmpty()) {
				lastDownloaded = 0;
				lastError = null;
				publish(cached, latest, "cache (repo unchanged)");
				state = State.LOADED;
				LOGGER.info("[Dyeluxe] NEU repo unchanged at {}, using {} cached dyes", shortCommit(), cached.size());
				return;
			}

			Map<String, String> dyeFiles = fetchDyeFileList(latest);
			Map<String, Dye> fresh = new java.util.concurrent.ConcurrentHashMap<>();
			java.util.List<CompletableFuture<Void>> downloads = new java.util.ArrayList<>();
			java.util.concurrent.atomic.AtomicInteger skipped = new java.util.concurrent.atomic.AtomicInteger();

			for (Map.Entry<String, String> file : dyeFiles.entrySet()) {
				String path = file.getKey();
				String sha = file.getValue();
				Dye old = cached.get(path);

				if (!force && old != null && old.sha().equals(sha)) {
					fresh.put(path, old);
					continue;
				}

				downloads.add(CompletableFuture.runAsync(() -> {
					try {
						Dye dye = fetchDye(latest, path, sha);
						if (dye != null) fresh.put(path, dye);
					} catch (RuntimeException e) {
						LOGGER.warn("[Dyeluxe] Skipping {}: could not read it", path, e);
						skipped.incrementAndGet();
					} catch (Exception e) {
						throw new java.util.concurrent.CompletionException(e);
					}
				}, DOWNLOADS));
			}
			int downloaded = downloads.size();
			try {
				CompletableFuture.allOf(downloads.toArray(CompletableFuture[]::new)).join();
			} catch (java.util.concurrent.CompletionException e) {
				throw e.getCause() instanceof Exception ex ? ex : e;
			}

			writeCache(skipped.get() > 0 ? null : latest, fresh);
			lastDownloaded = downloaded;
			lastError = null;
			publish(fresh, latest, "GitHub");
			state = State.LOADED;
			LOGGER.info("[Dyeluxe] Loaded {} dyes from NEU repo {} ({} files downloaded)", fresh.size(), shortCommit(), downloaded);
		} catch (Exception e) {
			lastError = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
			LOGGER.error("[Dyeluxe] Failed to update NEU repo", e);

			if (!cached.isEmpty()) {
				publish(cached, cachedCommit, "cache (GitHub failed)");
				state = State.LOADED;
			} else {
				state = State.FAILED;
			}
		}
	}

	private static void publish(Map<String, Dye> dyes, String atCommit, String from) {
		Map<String, String> byName = new HashMap<>();
		Map<String, Character> colorByName = new HashMap<>();
		Map<String, Integer> hexByName = new HashMap<>();
		for (Dye dye : dyes.values()) {
			byName.put(dye.name(), dye.texture());
			colorByName.put(dye.name(), dye.color());
			if (dye.hex() >= 0) hexByName.put(dye.name(), dye.hex());
		}
		textures = Map.copyOf(byName);
		colors = Map.copyOf(colorByName);
		hexes = Map.copyOf(hexByName);
		commit = atCommit;
		source = from;
		loadedAt = Instant.now();
		DyeluxeScreen.warmHeads();
	}

	private static String fetchLatestCommit() throws IOException, InterruptedException {
		String body = get(API + "/repos/" + REPO + "/commits/" + BRANCH, "application/vnd.github.sha");
		String sha = body.trim();
		if (!sha.matches("[0-9a-f]{40}")) throw new IOException("Unexpected commit response from GitHub");
		return sha;
	}

	private static Map<String, String> fetchDyeFileList(String atCommit) throws IOException, InterruptedException {
		String body = get(API + "/repos/" + REPO + "/git/trees/" + atCommit + ":items", "application/vnd.github+json");
		JsonObject tree = JsonParser.parseString(body).getAsJsonObject();
		Map<String, String> files = new HashMap<>();

		for (JsonElement element : tree.getAsJsonArray("tree")) {
			JsonObject entry = element.getAsJsonObject();
			String path = entry.get("path").getAsString();
			String sha = entry.get("sha").getAsString();
			if (path.contains("DYE") && path.matches("[A-Za-z0-9_]+\\.json") && sha.matches("[0-9a-f]{40}")
					&& "blob".equals(entry.get("type").getAsString())) {
				files.put(path, sha);
			}
		}

		if (files.isEmpty()) throw new IOException("No dye files found in the NEU repo");
		return files;
	}

	private static Dye fetchDye(String atCommit, String path, String sha) throws IOException, InterruptedException {
		String body = get(RAW + "/" + REPO + "/" + atCommit + "/items/" + path, null);
		JsonObject item = JsonParser.parseString(body).getAsJsonObject();

		String displayName = item.get("displayname").getAsString();
		String name = FORMATTING.matcher(displayName).replaceAll("").trim();
		Matcher texture = TEXTURE_VALUE.matcher(item.get("nbttag").getAsString());
		JsonArray lore = item.has("lore") ? item.getAsJsonArray("lore") : new JsonArray();
		String rarity = lore.isEmpty() ? "" : FORMATTING.matcher(lore.get(lore.size() - 1).getAsString()).replaceAll("").trim();

		if (!name.endsWith(" Dye") || !rarity.endsWith(" DYE") || !texture.find()) {
			LOGGER.warn("[Dyeluxe] Skipping {}: not a dye head", path);
			return null;
		}
		char color = displayName.length() > 1 && displayName.charAt(0) == '§' ? displayName.charAt(1) : 'f';
		Matcher hex = HEX.matcher(String.join(" ", lore.asList().stream().map(JsonElement::getAsString).toList()));
		return new Dye(sha, name, texture.group(1), color, hex.find() ? Integer.parseInt(hex.group(1), 16) : -1);
	}

	private static String get(String url, String accept) throws IOException, InterruptedException {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
				.timeout(Duration.ofSeconds(30))
				.header("User-Agent", USER_AGENT);
		if (accept != null) request.header("Accept", accept);

		HttpResponse<String> response = HTTP.send(request.GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		int status = response.statusCode();

		if (status == 403 || status == 429) {
			throw new IOException("GitHub rate limit reached (HTTP " + status + "), try again later");
		}
		if (status != 200) throw new IOException("HTTP " + status + " from " + URI.create(url).getHost());
		return response.body();
	}

	private static String cachedCommit() {
		JsonObject root = readCacheRoot();
		return root != null && root.has("commit") && !root.get("commit").isJsonNull() ? root.get("commit").getAsString() : null;
	}

	private static Map<String, Dye> readCache() {
		Map<String, Dye> dyes = new HashMap<>();
		JsonObject root = readCacheRoot();
		if (root == null || !root.has("dyes")) return dyes;

		for (JsonElement element : root.getAsJsonArray("dyes")) {
			JsonObject dye = element.getAsJsonObject();
			dyes.put(dye.get("file").getAsString(), new Dye(
					dye.get("sha").getAsString(),
					dye.get("name").getAsString(),
					dye.get("texture").getAsString(),
					dye.get("color").getAsString().charAt(0),
					dye.has("hex") ? Integer.parseInt(dye.get("hex").getAsString(), 16) : -1));
		}
		return dyes;
	}

	private static JsonObject readCacheRoot() {
		Path file = cacheFile();
		if (!Files.exists(file)) return null;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			if (!root.has("version") || root.get("version").getAsInt() != CACHE_VERSION) return null;
			return root;
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Ignoring unreadable cache {}", file, e);
			return null;
		}
	}

	private static void writeCache(String atCommit, Map<String, Dye> dyes) {
		JsonObject root = new JsonObject();
		root.addProperty("version", CACHE_VERSION);
		root.addProperty("commit", atCommit);
		root.addProperty("fetchedAt", Instant.now().toString());

		JsonArray list = new JsonArray();
		dyes.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
			JsonObject dye = new JsonObject();
			dye.addProperty("file", entry.getKey());
			dye.addProperty("sha", entry.getValue().sha());
			dye.addProperty("name", entry.getValue().name());
			dye.addProperty("texture", entry.getValue().texture());
			dye.addProperty("color", String.valueOf(entry.getValue().color()));
			if (entry.getValue().hex() >= 0) dye.addProperty("hex", String.format("%06X", entry.getValue().hex()));
			list.add(dye);
		});
		root.add("dyes", list);

		try {
			Files.createDirectories(cacheFile().getParent());
			Path tmp = cacheFile().resolveSibling("neu-dyes.json.tmp");
			Files.writeString(tmp, GSON.toJson(root));
			Files.move(tmp, cacheFile(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			LOGGER.warn("[Dyeluxe] Could not write cache {}", cacheFile(), e);
		}
	}
}
