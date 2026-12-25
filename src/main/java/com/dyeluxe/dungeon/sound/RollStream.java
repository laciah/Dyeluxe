package com.dyeluxe.dungeon.sound;

import net.minecraft.client.sounds.AudioStream;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.function.DoubleSupplier;
import javax.sound.sampled.AudioFormat;

final class RollStream implements AudioStream {
	private static final int ONE_CHANNEL = 1;

	private final float[] wholeRoll;
	private final DoubleSupplier rollTime;
	private boolean started;
	private int position;

	RollStream(float[] tick, List<Double> tickTimes, DoubleSupplier rollTime) {
		this.rollTime = rollTime;
		wholeRoll = new float[tickTimes.isEmpty() ? 0 : samplesIn(tickTimes.getLast()) + tick.length];
		for (double time : tickTimes) {
			int start = samplesIn(time);
			for (int index = 0; index < tick.length; index++) wholeRoll[start + index] += tick[index];
		}
	}

	private static int samplesIn(double seconds) {
		return (int) Math.round(seconds * SoundMixer.SAMPLES_PER_SECOND);
	}

	@Override
	public AudioFormat getFormat() {
		return new AudioFormat(SoundMixer.SAMPLES_PER_SECOND, Short.SIZE, ONE_CHANNEL, true, false);
	}

	@Override
	public ByteBuffer read(int bytes) {
		if (!started) {
			started = true;
			position = Math.min(wholeRoll.length, samplesIn(rollTime.getAsDouble()));
		}
		int count = Math.min(bytes / Short.BYTES, wholeRoll.length - position);
		if (count == 0) return null;
		ByteBuffer heard = ByteBuffer.allocateDirect(count * Short.BYTES).order(ByteOrder.LITTLE_ENDIAN);
		for (int index = 0; index < count; index++) {
			float sample = Math.clamp(wholeRoll[position], -1, 1);
			position++;
			heard.putShort((short) (sample * Short.MAX_VALUE));
		}
		return heard.flip();
	}

	@Override
	public void close() {}
}
