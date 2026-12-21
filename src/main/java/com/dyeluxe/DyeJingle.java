package com.dyeluxe;

import java.lang.reflect.Field;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

public final class DyeJingle {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	private static final float VOLUME = 1.0f;

	private static final float[][] NOTES = {
			{0, 0.500000f, 1.000000f},
			{1, 0.523810f, 1.047619f},
			{2, 0.555556f, 1.111111f},
			{3, 0.587302f, 1.174603f},
			{4, 0.619048f, 1.253968f},
			{5, 0.666667f, 1.333333f},
			{6, 0.698413f, 1.412698f},
			{7, 0.746032f, 1.492063f},
			{8, 0.793651f, 1.587302f},
			{9, 0.825397f, 1.666667f},
			{10, 0.888889f, 1.777778f},
			{11, 0.936508f, 1.873016f},
			{13, 0.793651f, 1.000000f, 1.174603f},
			{16, 0.793651f, 1.000000f, 1.174603f},
			{19, 0.793651f, 1.000000f, 1.174603f},
			{24, 1.000000f, 2.000000f},
			{25, 0.936508f, 1.873016f},
			{26, 0.888889f, 1.777778f},
			{27, 0.825397f, 1.666667f},
			{28, 0.793651f, 1.587302f},
			{29, 0.746032f, 1.492063f},
			{30, 0.698413f, 1.412698f},
			{31, 0.666667f, 1.333333f},
			{32, 0.619048f, 1.253968f},
			{33, 0.587302f, 1.174603f},
			{34, 0.555556f, 1.111111f},
			{35, 0.523810f, 1.047619f},
			{37, 0.888889f, 1.111111f, 1.333333f},
			{40, 0.888889f, 1.111111f, 1.333333f},
			{43, 0.888889f, 1.111111f, 1.333333f},
			{48, 0.500000f, 2.000000f},
			{49, 0.523810f, 1.873016f},
			{50, 0.555556f, 1.777778f},
			{51, 0.587302f, 1.666667f},
			{52, 0.619048f, 1.587302f},
			{53, 0.666667f, 1.492063f},
			{54, 0.698413f, 1.412698f},
			{55, 0.746032f, 1.333333f},
			{56, 0.793651f, 1.253968f},
			{57, 0.825397f, 1.174603f},
			{58, 0.888889f, 1.111111f},
			{59, 0.936508f, 1.047619f},
			{60, 1.000000f, 1.000000f},
			{61, 1.047619f, 0.936508f},
			{62, 1.111111f, 0.888889f},
			{63, 1.174603f, 0.825397f},
			{64, 1.253968f, 0.793651f},
			{65, 1.333333f, 0.746032f},
			{66, 1.412698f, 0.698413f},
			{67, 1.492063f, 0.666667f},
			{68, 1.587302f, 0.619048f},
			{69, 1.666667f, 0.587302f},
			{70, 1.777778f, 0.555556f},
			{71, 1.873016f, 0.523810f},
			{72, 0.619048f, 0.746032f, 1.000000f, 1.253968f, 1.492063f, 2.000000f},
			{74, 0.619048f, 0.746032f, 1.000000f, 1.253968f, 1.492063f, 2.000000f},
			{76, 0.619048f, 0.746032f, 1.000000f, 1.253968f, 1.492063f, 2.000000f},
			{78, 0.619048f, 0.746032f, 1.000000f, 1.253968f, 1.492063f, 2.000000f},
			{80, 0.619048f, 0.746032f, 1.000000f, 1.253968f, 1.492063f, 2.000000f},
			{82, 0.619048f, 0.746032f, 1.000000f, 1.253968f, 1.492063f, 2.000000f, 0.500000f},
	};

	private static int position = -1;
	private static long lastStepNanos;
	private static final long MIN_STEP_NANOS = 35_000_000L;

	private DyeJingle() {}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(DyeJingle::tick);
	}

	public static void play() {
		playTick(Minecraft.getInstance(), 0);
		position = 1;
		lastStepNanos = System.nanoTime();
	}

	private static int lastTick() {
		return (int) NOTES[NOTES.length - 1][0];
	}

	private static void tick(Minecraft client) {
		if (position < 0) return;
		long now = System.nanoTime();
		if (now - lastStepNanos < MIN_STEP_NANOS) return;
		lastStepNanos = now;

		playTick(client, position);
		position++;
		if (position > lastTick()) position = -1;
	}

	public static void preload(Minecraft client) {
		try {
			SoundManager manager = client.getSoundManager();
			WeighedSoundEvents event = manager.getSoundEvent(SoundEvents.NOTE_BLOCK_PLING.value().location());
			if (event == null) return;
			Sound sound = event.getSound(RandomSource.create());

			for (Field field : SoundManager.class.getDeclaredFields()) {
				if (field.getType() == SoundEngine.class) {
					field.setAccessible(true);
					((SoundEngine) field.get(manager)).requestPreload(sound);
					return;
				}
			}
		} catch (Exception e) {
			LOGGER.warn("[Dyeluxe] Could not preload the dye jingle sound", e);
		}
	}

	private static void playTick(Minecraft client, int tick) {
		for (float[] row : NOTES) {
			if ((int) row[0] != tick) continue;
			for (int i = 1; i < row.length; i++) {
				client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), row[i], VOLUME));
			}
		}
	}
}
