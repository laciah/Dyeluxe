package com.dyeluxe.dungeon.sound;

import com.dyeluxe.Dyeluxe;
import net.minecraft.server.packs.resources.ResourceProvider;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

final class SoundMixer {
	static final int SAMPLES_PER_SECOND = 44100;
	private static final double LOUDEST = .8;

	private final double[] mix;

	private SoundMixer(double length) {
		mix = new double[(int) (length * SAMPLES_PER_SECOND)];
	}

	static float[] mix(ResourceProvider resources, List<SoundSlice> slices) {
		double length = slices.stream().mapToDouble(slice -> slice.startsAt() + slice.lasts()).max().orElse(0);
		SoundMixer mixer = new SoundMixer(length);
		Map<String, VanillaSound> sounds = slices.parallelStream().map(SoundSlice::file).distinct()
				.collect(Collectors.toConcurrentMap(Function.identity(), file -> load(resources, file)));
		for (SoundSlice slice : slices) mixer.add(slice, sounds.get(slice.file()));
		return mixer.finished();
	}

	private static VanillaSound load(ResourceProvider resources, String file) {
		try {
			return VanillaSound.load(resources, file);
		} catch (IOException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not read the sound {}", file, error);
			return VanillaSound.SILENCE;
		}
	}

	private void add(SoundSlice slice, VanillaSound sound) {
		int start = (int) (slice.startsAt() * SAMPLES_PER_SECOND);
		int length = (int) (slice.lasts() * SAMPLES_PER_SECOND);
		SoundFilter noLows = SoundFilter.keepAbove(slice.lowest(), SAMPLES_PER_SECOND);
		SoundFilter noHighs = SoundFilter.keepBelow(slice.highest(), SAMPLES_PER_SECOND);
		for (int index = 0; index < length && start + index < mix.length; index++) {
			double fadesOut = 1 - index / (double) length;
			double seconds = slice.skips() + index * slice.speed() / SAMPLES_PER_SECOND;
			double sample = noHighs.next(noLows.next(sound.at(seconds)));
			mix[start + index] += sample * slice.volume() * fadesOut;
		}
	}

	private float[] finished() {
		double loudest = Double.MIN_NORMAL;
		for (double sample : mix) loudest = Math.max(loudest, Math.abs(sample));
		float[] samples = new float[mix.length];
		for (int index = 0; index < mix.length; index++) samples[index] = (float) (mix[index] * LOUDEST / loudest);
		return samples;
	}
}
