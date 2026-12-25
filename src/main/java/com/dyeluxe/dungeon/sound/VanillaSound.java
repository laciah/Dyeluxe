package com.dyeluxe.dungeon.sound;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;

import java.io.IOException;
import java.util.Arrays;

record VanillaSound(float[] samples, double samplesPerSecond) {
	static final VanillaSound SILENCE = new VanillaSound(new float[0], 1);
	private static final double LONGEST = .7;
	private static final double QUIET_START = .12;
	private static final double KEPT_BEFORE_START = .00028;
	private static final float QUIETEST_FILE = .02F;

	static VanillaSound load(ResourceProvider resources, String file) throws IOException {
		Identifier path = Identifier.withDefaultNamespace("sounds/" + file + ".ogg");
		try (JOrbisAudioStream stream = new JOrbisAudioStream(resources.open(path))) {
			FloatArrayList heard = new FloatArrayList();
			int channels = stream.getFormat().getChannels();
			double samplesPerSecond = stream.getFormat().getSampleRate();
			while (heard.size() < LONGEST * samplesPerSecond * channels && stream.readChunk(heard::add)) {}
			int length = (int) Math.min(heard.size() / channels, LONGEST * samplesPerSecond);
			float[] samples = new float[length];
			for (int index = 0; index < length * channels; index++) samples[index / channels] += heard.getFloat(index) / channels;
			return new VanillaSound(samples, samplesPerSecond).readyToMix();
		}
	}

	private VanillaSound readyToMix() {
		float loudest = QUIETEST_FILE;
		for (float sample : samples) loudest = Math.max(loudest, Math.abs(sample));
		int start = 0;
		while (start < samples.length && Math.abs(samples[start]) < QUIET_START * loudest) start++;
		int from = Math.max(0, start - (int) (KEPT_BEFORE_START * samplesPerSecond));
		float[] ready = Arrays.copyOfRange(samples, from, samples.length);
		for (int index = 0; index < ready.length; index++) ready[index] /= loudest;
		return new VanillaSound(ready, samplesPerSecond);
	}

	double at(double seconds) {
		double place = seconds * samplesPerSecond;
		int before = (int) place;
		if (before >= samples.length) return 0;
		float next = before + 1 < samples.length ? samples[before + 1] : 0;
		return samples[before] + (next - samples[before]) * (place - before);
	}
}
