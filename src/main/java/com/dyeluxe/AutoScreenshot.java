package com.dyeluxe;

import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.textures.GpuTexture;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.util.Util;

public final class AutoScreenshot {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");
	private static volatile boolean busy;

	private AutoScreenshot() {}

	static void take(String dyeName) {
		Minecraft mc = Minecraft.getInstance();
		if (!DyeluxeSettings.autoScreenshot() || busy || mc.player == null || dyeName == null) return;
		var target = mc.gameRenderer.mainRenderTarget();
		GpuTexture tex = target.getColorTexture();
		if (tex == null) return;
		int w = target.width, h = target.height, bs = tex.getFormat().blockSize();
		busy = true;
		try {
			var device = RenderSystem.getDevice();
			GpuBuffer buf = device.createBuffer(() -> "Dyeluxe auto screenshot", 9, (long) w * h * bs);
			device.createCommandEncoder().copyTextureToBuffer(tex, buf, 0L, () -> {
				int[] px = new int[w * h];
				try (var view = buf.map(true, false)) {
					IntBuffer ints = view.data().asIntBuffer();
					ints.get(0, px);
				} catch (Exception e) {
					LOGGER.error("[Dyeluxe] Auto screenshot: couldn't read the frame", e);
					busy = false;
					return;
				} finally {
					buf.close();
				}
				Util.ioPool().execute(() -> save(px, w, h, dyeName));
			}, 0);
		} catch (Exception e) {
			LOGGER.error("[Dyeluxe] Auto screenshot failed", e);
			busy = false;
		}
	}

	private static void save(int[] px, int w, int h, String dyeName) {
		try (NativeImage img = new NativeImage(w, h, false)) {
			for (int y = 0; y < h; y++) {
				int row = y * w, out = h - y - 1;
				for (int x = 0; x < w; x++) img.setPixelABGR(x, out, px[row + x] | 0xFF000000);
			}
			File dir = new File(Minecraft.getInstance().gameDirectory, Screenshot.SCREENSHOT_DIR);
			dir.mkdirs();
			File file = fileFor(dir, dyeName);
			img.writeToFile(file);
			Minecraft.getInstance().execute(() -> announce(dyeName, file));
		} catch (Exception e) {
			LOGGER.error("[Dyeluxe] Auto screenshot: couldn't save it", e);
		} finally {
			busy = false;
		}
	}

	private static File fileFor(File dir, String dyeName) {
		String base = Util.getFilenameFormattedDateTime() + "_" + dyeName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
		File f = new File(dir, base + ".png");
		for (int i = 2; f.exists(); i++) f = new File(dir, base + "_" + i + ".png");
		return f;
	}

	private static final java.util.Set<File> SAVED = java.util.concurrent.ConcurrentHashMap.newKeySet();

	private static void announce(String dyeName, File file) {
		File abs = file.getAbsoluteFile();
		SAVED.add(abs);
		Component line = DyeluxeText.prefix()
				.append(Component.literal(dyeName).withStyle(DyePurchase.dyeColor(dyeName)))
				.append(Component.literal(" drop saved ").withStyle(ChatFormatting.GRAY))
				.append(Component.literal("(click to copy)").withStyle(ChatFormatting.DARK_GRAY))
				.withStyle(s -> s.withClickEvent(new ClickEvent.OpenFile(abs))
						.withHoverEvent(new HoverEvent.ShowText(Component.literal("Copy the screenshot to your clipboard").withStyle(ChatFormatting.GRAY))));
		DyeluxeText.sendQuiet(line);
	}

	public static boolean copy(File f) {
		File abs = f.getAbsoluteFile();
		if (!SAVED.contains(abs)) return false;
		if (!abs.isFile()) return true;
		Util.ioPool().execute(() -> {
			try {
				byte[] png = Files.readAllBytes(abs.toPath());
				boolean windows = Util.getPlatform() == Util.OS.WINDOWS;
				byte[] data = windows ? bmp(png) : png;
				Minecraft.getInstance().execute(() -> ImageClipboard.set(windows ? "image/bmp" : "image/png", data));
			} catch (Exception e) {
				LOGGER.error("[Dyeluxe] Auto screenshot: couldn't copy it to the clipboard", e);
			}
		});
		return true;
	}

	private static byte[] bmp(byte[] png) throws IOException {
		try (NativeImage img = NativeImage.read(png)) {
			int w = img.getWidth(), h = img.getHeight();
			int[] px = new int[w * h];
			for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) px[y * w + x] = img.getPixel(x, y);
			return ImageClipboard.bmp(w, h, px);
		}
	}
}
