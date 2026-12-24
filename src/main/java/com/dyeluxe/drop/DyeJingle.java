package com.dyeluxe.drop;

import com.dyeluxe.mixin.SoundManagerAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

import java.util.concurrent.TimeUnit;

public final class DyeJingle {
	private static final float VOLUME = 1.0f;
	private static final long SHORTEST_STEP = TimeUnit.MILLISECONDS.toNanos(35);
	private static final int STOPPED = -1;

	private static int position = STOPPED;
	private static long lastStepAt;

	private DyeJingle() {}

	public static void init() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> preload(client));
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> preload(client));
		ClientTickEvents.END_CLIENT_TICK.register(DyeJingle::tick);
	}

	public static void play() {
		playNotes(Minecraft.getInstance(), 0);
		position = 1;
		lastStepAt = System.nanoTime();
	}

	private static void tick(Minecraft client) {
		if (position == STOPPED) return;
		long now = System.nanoTime();
		if (now - lastStepAt < SHORTEST_STEP) return;
		lastStepAt = now;

		playNotes(client, position);
		position++;
		if (position > JingleNotes.LAST_TICK) position = STOPPED;
	}

	private static void playNotes(Minecraft client, int tick) {
		for (float pitch : JingleNotes.at(tick)) {
			client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), pitch, VOLUME));
		}
	}

	private static void preload(Minecraft client) {
		SoundManager manager = client.getSoundManager();
		WeighedSoundEvents event = manager.getSoundEvent(SoundEvents.NOTE_BLOCK_PLING.value().location());
		if (event != null) ((SoundManagerAccessor) manager).dyeluxe$engine().requestPreload(event.getSound(RandomSource.create()));
	}
}
