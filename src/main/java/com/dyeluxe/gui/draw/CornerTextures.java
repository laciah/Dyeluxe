package com.dyeluxe.gui.draw;

import com.dyeluxe.Dyeluxe;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

final class CornerTextures {
	private static final int WHITE = 0xFFFFFF;
	private static final int ROUND_SAMPLES = 4;
	private static final int SQUIRCLE_SAMPLES = 8;
	private static final int MOST_INSETS = 8;
	private static final int SOLID = 255;
	private static final double MIDDLE_OF_SAMPLE = 0.5;
	private static final int SQUIRCLE_POWER = 4;
	private static final Int2ObjectMap<Identifier> ROUND = new Int2ObjectOpenHashMap<>();
	private static final Int2ObjectMap<Identifier> SQUIRCLE = new Int2ObjectOpenHashMap<>();

	@FunctionalInterface
	private interface InsideShape {
		boolean contains(double pixelX, double pixelY);
	}

	private CornerTextures() {}

	static Identifier round(int radius) {
		return ROUND.computeIfAbsent(radius, CornerTextures::makeRound);
	}

	static Identifier squircle(int corner, int inset) {
		int key = corner * MOST_INSETS + inset;
		return SQUIRCLE.computeIfAbsent(key, unused -> makeSquircle(corner, inset));
	}

	private static Identifier makeRound(int radius) {
		int size = 2 * radius;
		InsideShape shape = (pixelX, pixelY) -> {
			double sideways = pixelX - nearestCentre(pixelX, size, radius);
			double upDown = pixelY - nearestCentre(pixelY, size, radius);
			return sideways * sideways + upDown * upDown <= radius * radius;
		};
		return register("corner_" + radius, "corner " + radius, paint(size, ROUND_SAMPLES, shape));
	}

	private static Identifier makeSquircle(int corner, int inset) {
		InsideShape shape = (pixelX, pixelY) -> depthInSquircle(pixelX, pixelY, corner) >= inset;
		String name = "frame_corner_" + corner + "_" + inset;
		return register(name, name, paint(2 * corner, SQUIRCLE_SAMPLES, shape));
	}

	private static NativeImage paint(int size, int samples, InsideShape shape) {
		NativeImage image = new NativeImage(size, size, true);
		for (int pixelY = 0; pixelY < size; pixelY++) {
			for (int pixelX = 0; pixelX < size; pixelX++) {
				int opacity = (int) Math.round(howMuchInside(pixelX, pixelY, samples, shape) * SOLID);
				image.setPixel(pixelX, pixelY, ARGB.color(opacity, WHITE));
			}
		}
		return image;
	}

	private static double howMuchInside(int pixelX, int pixelY, int samples, InsideShape shape) {
		int inside = 0;
		for (int row = 0; row < samples; row++) {
			for (int column = 0; column < samples; column++) {
				double sampleX = pixelX + (column + MIDDLE_OF_SAMPLE) / samples;
				double sampleY = pixelY + (row + MIDDLE_OF_SAMPLE) / samples;
				if (shape.contains(sampleX, sampleY)) inside++;
			}
		}
		return inside / (double) (samples * samples);
	}

	private static double nearestCentre(double position, double size, double radius) {
		return Math.max(radius, Math.min(size - radius, position));
	}

	private static double depthInSquircle(double pixelX, double pixelY, int corner) {
		double size = 2.0 * corner;
		double sideways = Math.abs(pixelX - nearestCentre(pixelX, size, corner));
		double upDown = Math.abs(pixelY - nearestCentre(pixelY, size, corner));
		if (sideways == 0 || upDown == 0) return Math.min(Math.min(pixelX, size - pixelX), Math.min(pixelY, size - pixelY));
		double distance = Math.pow(Math.pow(sideways, SQUIRCLE_POWER) + Math.pow(upDown, SQUIRCLE_POWER), 1.0 / SQUIRCLE_POWER);
		int slopePower = SQUIRCLE_POWER - 1;
		double steepness = Math.hypot(Math.pow(sideways, slopePower), Math.pow(upDown, slopePower));
		double slope = steepness / Math.pow(distance, slopePower);
		return (corner - distance) / slope;
	}

	private static Identifier register(String file, String label, NativeImage image) {
		Identifier id = Dyeluxe.id("menu/" + file);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Dyeluxe " + label, image));
		return id;
	}
}
