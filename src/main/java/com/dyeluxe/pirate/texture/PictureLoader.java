package com.dyeluxe.pirate.texture;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.pirate.art.PaintJob;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class PictureLoader {
	private static final double USUAL_SCREEN_HEIGHT = 1080;
	private static final double SMALLEST_SCREEN = .5;

	private static volatile PictureSet loaded;
	private static volatile boolean started;

	private PictureLoader() {}

	public static PictureSet pictures() {
		return loaded;
	}

	public static void load(Runnable whenLoaded) {
		if (started) return;
		started = true;
		Minecraft client = Minecraft.getInstance();
		double screen = Math.max(SMALLEST_SCREEN, client.getWindow().getHeight() / USUAL_SCREEN_HEIGHT);
		thread(() -> paintAll(client, screen, whenLoaded)).start();
	}

	private static void paintAll(Minecraft client, double screen, Runnable whenLoaded) {
		int halfTheProcessor = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
		ExecutorService pool = Executors.newFixedThreadPool(halfTheProcessor, PictureLoader::thread);
		try {
			long startedAt = System.nanoTime();
			List<PaintJob> jobs = PaintJob.all(screen);
			List<CompletableFuture<PictureLayers>> painting = new ArrayList<>();
			for (PaintJob job : jobs) {
				painting.add(CompletableFuture.supplyAsync(() -> PictureLayers.of(job.painter().get()), pool));
			}
			List<PictureLayers> painted = new ArrayList<>();
			for (CompletableFuture<PictureLayers> layers : painting) painted.add(layers.join());
			long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
			client.execute(() -> uploadAll(jobs, painted, millis, whenLoaded));
		} catch (Throwable error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Could not make the drop popup", error);
			started = false;
		} finally {
			pool.shutdown();
		}
	}

	private static void uploadAll(List<PaintJob> jobs, List<PictureLayers> painted, long millis, Runnable whenLoaded) {
		try {
			List<Picture> pictures = new ArrayList<>();
			for (int index = 0; index < jobs.size(); index++) {
				pictures.add(PictureUploader.upload(jobs.get(index).name(), painted.get(index)));
			}
			loaded = new PictureSet(pictures);
			Dyeluxe.LOGGER.info("[Dyeluxe] Drop popup ready ({} ms, {} MB on the graphics card, drawn 1:1 for your screen, made once for every dye)",
					millis, String.format(Locale.ROOT, "%.1f", PictureUploader.megabytes()));
			whenLoaded.run();
		} catch (Throwable error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Could not upload the drop popup", error);
			started = false;
		}
	}

	private static Thread thread(Runnable work) {
		Thread thread = new Thread(work, "Dyeluxe popup");
		thread.setDaemon(true);
		thread.setPriority(Thread.MIN_PRIORITY);
		return thread;
	}
}
