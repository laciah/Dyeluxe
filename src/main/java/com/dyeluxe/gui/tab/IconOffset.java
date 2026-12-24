package com.dyeluxe.gui.tab;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.ARGB;

import java.io.InputStream;
import java.util.Optional;

record IconOffset(double moveX, double moveY) {
	private static final IconOffset NONE = new IconOffset(0, 0);
	private static final int ICON_SIZE = 16;
	private static final double WANTED_MIDDLE_X = 8;
	private static final double WANTED_MIDDLE_Y = 7.5;
	private static final double TOO_DARK = 0.35;
	private static final double IGNORED_AT_EDGE = 0.03;

	static IconOffset of(Identifier icon) {
		Optional<Resource> file = Minecraft.getInstance().getResourceManager().getResource(icon);
		if (file.isEmpty()) return NONE;
		try (InputStream input = file.get().open(); NativeImage image = NativeImage.read(input)) {
			return toCentre(image);
		} catch (Exception error) {
			return NONE;
		}
	}

	private static IconOffset toCentre(NativeImage image) {
		int width = image.getWidth();
		int height = Math.min(image.getHeight(), width);
		double brightest = 0;
		for (int pixelY = 0; pixelY < height; pixelY++) {
			for (int pixelX = 0; pixelX < width; pixelX++) brightest = Math.max(brightest, light(image.getPixel(pixelX, pixelY)));
		}
		if (brightest == 0) return NONE;

		double[] columns = new double[width];
		double[] rows = new double[height];
		double total = 0;
		for (int pixelY = 0; pixelY < height; pixelY++) {
			for (int pixelX = 0; pixelX < width; pixelX++) {
				double light = light(image.getPixel(pixelX, pixelY));
				if (light <= brightest * TOO_DARK) continue;
				columns[pixelX] += light;
				rows[pixelY] += light;
				total += light;
			}
		}
		return new IconOffset(WANTED_MIDDLE_X - middle(columns, total), WANTED_MIDDLE_Y - middle(rows, total));
	}

	private static double light(int colour) {
		int brightestChannel = Math.max(ARGB.red(colour), Math.max(ARGB.green(colour), ARGB.blue(colour)));
		return brightestChannel * ARGB.alpha(colour);
	}

	private static double middle(double[] light, double total) {
		double ignored = total * IGNORED_AT_EDGE;
		int first = 0;
		double lightBefore = light[first];
		while (lightBefore <= ignored) lightBefore += light[++first];
		int last = light.length - 1;
		double lightAfter = light[last];
		while (lightAfter <= ignored) lightAfter += light[--last];
		return (first + last + 1) / 2.0 * ICON_SIZE / light.length;
	}
}
