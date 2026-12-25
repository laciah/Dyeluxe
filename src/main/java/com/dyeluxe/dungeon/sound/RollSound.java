package com.dyeluxe.dungeon.sound;

import com.dyeluxe.Dyeluxe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.util.valueproviders.ConstantFloat;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.DoubleSupplier;

public final class RollSound extends AbstractSoundInstance {
	private static final Identifier NAME = Dyeluxe.id("case_roll");
	private static final int HEARD_FROM = 16;
	private static final Sound SOUND = new Sound(NAME, ConstantFloat.of(1), ConstantFloat.of(1), 1,
			Sound.Type.FILE, true, false, HEARD_FROM);
	private static CompletableFuture<float[]> mixedTick;

	private final CompletableFuture<float[]> tick;
	private final List<Double> tickTimes;
	private final DoubleSupplier rollTime;

	public RollSound(CompletableFuture<float[]> tick, List<Double> tickTimes, DoubleSupplier rollTime) {
		super(NAME, SoundSource.UI, SoundInstance.createUnseededRandom());
		this.tick = tick;
		this.tickTimes = tickTimes;
		this.rollTime = rollTime;
		sound = SOUND;
		relative = true;
		attenuation = Attenuation.NONE;
	}

	public static CompletableFuture<float[]> mixTick() {
		if (mixedTick == null) {
			ResourceManager vanilla = Minecraft.getInstance().getVanillaPackResources().asResourceManager();
			mixedTick = CompletableFuture.supplyAsync(() -> SoundMixer.mix(vanilla, ClackFile.read()), Util.nonCriticalIoPool());
		}
		return mixedTick;
	}

	public void play() {
		Minecraft.getInstance().getSoundManager().play(this);
	}

	public void stop() {
		Minecraft.getInstance().getSoundManager().stop(this);
	}

	@Override
	public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary library, Identifier file, boolean repeats) {
		return tick.thenApply(samples -> new RollStream(samples, tickTimes, rollTime));
	}

	@Override
	public WeighedSoundEvents getOrResolve(SoundManager manager) {
		soundEvent = new WeighedSoundEvents(NAME, null);
		soundEvent.addSound(SOUND);
		return soundEvent;
	}
}
