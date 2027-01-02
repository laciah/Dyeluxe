package com.dyeluxe.screenshot;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.chat.ChatNotice;
import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dye.DyeLooks;
import com.mojang.blaze3d.pipeline.RenderTarget;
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
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;

import java.io.File;
import java.nio.file.Files;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AutoScreenshot {
	private static final Set<File> SAVED = ConcurrentHashMap.newKeySet();

	private static volatile boolean busy;

	private AutoScreenshot() {}

	public static void take(String dye) {
		Minecraft client = Minecraft.getInstance();
		if (!Settings.autoScreenshot() || busy || client.player == null || dye == null) return;
		RenderTarget target = client.gameRenderer.mainRenderTarget();
		GpuTexture frame = target.getColorTexture();
		if (frame == null) return;
		busy = true;
		try {
			readFrame(frame, target.width, target.height, dye);
		} catch (Exception error) {
			notSaved(error);
		}
	}

	private static void readFrame(GpuTexture frame, int width, int height, String dye) {
		var device = RenderSystem.getDevice();
		long size = (long) width * height * frame.getFormat().blockSize();
		int usage = GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_MAP_READ;
		GpuBuffer buffer = device.createBuffer(() -> "Dyeluxe auto screenshot", usage, size);
		device.createCommandEncoder().copyTextureToBuffer(frame, buffer, 0L, () -> {
			int[] pixels = new int[width * height];
			try (var view = buffer.map(true, false)) {
				view.data().asIntBuffer().get(0, pixels);
			} catch (Exception error) {
				notSaved(error);
				return;
			} finally {
				buffer.close();
			}
			letGameGoFirst(() -> save(pixels, width, height, dye));
		}, 0);
	}

	private static void letGameGoFirst(Runnable work) {
		Thread thread = new Thread(work, "Dyeluxe screenshot");
		thread.setPriority(Thread.MIN_PRIORITY);
		thread.start();
	}

	private static void save(int[] pixels, int width, int height, String dye) {
		try (NativeImage image = new NativeImage(width, height, false)) {
			drawUpright(image, pixels, width, height);
			File file = newFile(dye);
			image.writeToFile(file);
			Minecraft.getInstance().execute(() -> announce(dye, file));
		} catch (Exception error) {
			notSaved(error);
		} finally {
			busy = false;
		}
	}

	private static void notSaved(Exception error) {
		busy = false;
		Dyeluxe.LOGGER.error("[Dyeluxe] Auto screenshot: couldn't save it", error);
		Minecraft.getInstance().execute(() -> ChatNotice.WARNING.show("Couldn't save the screenshot!"));
	}

	private static void drawUpright(NativeImage image, int[] pixels, int width, int height) {
		for (int pixelY = 0; pixelY < height; pixelY++) {
			int row = (height - pixelY - 1) * width;
			for (int pixelX = 0; pixelX < width; pixelX++) image.setPixelABGR(pixelX, pixelY, ARGB.opaque(pixels[row + pixelX]));
		}
	}

	private static File newFile(String dye) {
		File folder = new File(Minecraft.getInstance().gameDirectory, Screenshot.SCREENSHOT_DIR);
		folder.mkdirs();
		String name = Util.getFilenameFormattedDateTime() + "_" + dye.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
		File file = new File(folder, name + ".png");
		for (int index = 2; file.exists(); index++) file = new File(folder, name + "_" + index + ".png");
		return file;
	}

	private static void announce(String dye, File file) {
		File saved = file.getAbsoluteFile();
		SAVED.add(saved);
		Component hint = Component.literal("Copy the screenshot to your clipboard").withStyle(ChatFormatting.GRAY);
		ChatText.sendQuiet(ChatText.prefix()
				.append(Component.literal(dye).withStyle(DyeLooks.nameColour(dye)))
				.append(Component.literal(" drop saved ").withStyle(ChatFormatting.GRAY))
				.append(Component.literal("(click to copy)").withStyle(ChatFormatting.DARK_GRAY))
				.withStyle(style -> style.withClickEvent(new ClickEvent.OpenFile(saved)).withHoverEvent(new HoverEvent.ShowText(hint))));
	}

	public static boolean copy(File file) {
		File saved = file.getAbsoluteFile();
		if (!SAVED.contains(saved)) return false;
		Util.ioPool().execute(() -> copyToClipboard(saved));
		return true;
	}

	private static void copyToClipboard(File file) {
		try {
			byte[] png = Files.readAllBytes(file.toPath());
			boolean windows = Util.getPlatform() == Util.OS.WINDOWS;
			byte[] picture = windows ? Bitmap.fromPng(png) : png;
			Minecraft.getInstance().execute(() -> copied(ImageClipboard.set(windows ? "image/bmp" : "image/png", picture)));
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Auto screenshot: couldn't copy it to the clipboard", error);
			Minecraft.getInstance().execute(() -> copied(false));
		}
	}

	private static void copied(boolean worked) {
		if (worked) ChatNotice.SUCCESS.show("Screenshot copied!");
		else ChatNotice.WARNING.show("Couldn't copy the screenshot!");
	}
}
