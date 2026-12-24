package com.dyeluxe.dye;

import com.dyeluxe.Dyeluxe;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class DyeHeads {
	private static final long WAIT_BEFORE_RETRY = TimeUnit.SECONDS.toNanos(30);
	private static final int DOWNLOADS_AT_ONCE = 3;
	private static final Runnable NOTHING = () -> {};
	private static final ExecutorService WORKER = Executors.newFixedThreadPool(DOWNLOADS_AT_ONCE, work -> {
		Thread thread = new Thread(work, "Dyeluxe heads");
		thread.setDaemon(true);
		thread.setPriority(Thread.MIN_PRIORITY);
		return thread;
	});

	private enum Look {
		COLOUR(""), GREY("_grey");

		final String suffix;
		final Map<String, Identifier> ready = new ConcurrentHashMap<>();
		final Set<String> pending = ConcurrentHashMap.newKeySet();
		final Map<String, Long> retryAt = new ConcurrentHashMap<>();

		Look(String suffix) {
			this.suffix = suffix;
		}
	}

	private static final Map<String, Skin> SKINS = new ConcurrentHashMap<>();
	private static final Map<String, Object> LOCKS = new ConcurrentHashMap<>();

	private DyeHeads() {}

	public static Identifier skin(String dyeName, boolean grey) {
		Look look = grey ? Look.GREY : Look.COLOUR;
		Identifier ready = look.ready.get(dyeName);
		if (ready != null) return ready;
		if (DyeLooks.skin(dyeName) == null) return null;
		Long retryAt = look.retryAt.get(dyeName);
		if (retryAt != null && System.nanoTime() - retryAt < 0) return null;
		if (look.pending.add(dyeName)) WORKER.execute(() -> load(dyeName, look, NOTHING));
		return null;
	}

	public static void whenReady(String dyeName, Runnable done) {
		if (Look.COLOUR.ready.containsKey(dyeName) || DyeLooks.skin(dyeName) == null) done.run();
		else Thread.ofVirtual().name("Dyeluxe head").start(() -> load(dyeName, Look.COLOUR, done));
	}

	public static int[] faces(String dyeName) {
		Skin skin = dyeName == null ? null : SKINS.get(dyeName);
		return skin == null ? null : skin.faces();
	}

	private static void load(String dyeName, Look look, Runnable done) {
		NativeImage image = image(dyeName, look);
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			if (image != null) register(client, dyeName, look, image);
			look.pending.remove(dyeName);
			done.run();
		});
	}

	private static NativeImage image(String dyeName, Look look) {
		try {
			return skin(dyeName).image(look == Look.GREY);
		} catch (Exception error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not read the {} head: {}", dyeName, error.toString());
			look.retryAt.put(dyeName, System.nanoTime() + WAIT_BEFORE_RETRY);
			return null;
		}
	}

	private static void register(Minecraft client, String dyeName, Look look, NativeImage image) {
		if (look.ready.containsKey(dyeName)) {
			image.close();
			return;
		}
		String name = dyeName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
		Identifier id = Dyeluxe.id("head/" + name + look.suffix);
		client.getTextureManager().register(id, new DynamicTexture(() -> "Dyeluxe head " + dyeName, image));
		look.ready.put(dyeName, id);
	}

	private static Skin skin(String dyeName) throws IOException, InterruptedException {
		synchronized (LOCKS.computeIfAbsent(dyeName, name -> new Object())) {
			Skin skin = SKINS.get(dyeName);
			if (skin == null) SKINS.put(dyeName, skin = SkinFiles.read(dyeName));
			return skin;
		}
	}
}
